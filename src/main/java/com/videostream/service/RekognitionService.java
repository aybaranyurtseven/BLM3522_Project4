package com.videostream.service;

import com.videostream.dto.AnalysisResponse;
import com.videostream.dto.LabelResponse;
import com.videostream.model.AnalysisResult;
import com.videostream.model.AnalysisStatus;
import com.videostream.model.AnalysisType;
import com.videostream.model.DetectedLabel;
import com.videostream.model.Video;
import com.videostream.model.VideoStatus;
import com.videostream.repository.AnalysisResultRepository;
import com.videostream.repository.DetectedLabelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.rekognition.RekognitionClient;
import software.amazon.awssdk.services.rekognition.model.GetLabelDetectionRequest;
import software.amazon.awssdk.services.rekognition.model.GetLabelDetectionResponse;
import software.amazon.awssdk.services.rekognition.model.Label;
import software.amazon.awssdk.services.rekognition.model.LabelDetection;
import software.amazon.awssdk.services.rekognition.model.LabelDetectionSortBy;
import software.amazon.awssdk.services.rekognition.model.NotificationChannel;
import software.amazon.awssdk.services.rekognition.model.Parent;
import software.amazon.awssdk.services.rekognition.model.StartLabelDetectionRequest;
import software.amazon.awssdk.services.rekognition.model.StartLabelDetectionResponse;
import software.amazon.awssdk.services.rekognition.model.VideoJobStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RekognitionService {

    private final RekognitionClient rekognitionClient;
    private final AnalysisResultRepository analysisResultRepository;
    private final DetectedLabelRepository detectedLabelRepository;
    private final VideoService videoService;

    @Value("${aws.sns.topic-arn:}")
    private String snsTopicArn;

    @Value("${aws.rekognition.role-arn:}")
    private String rekognitionRoleArn;

    /**
     * Start label detection analysis on a video stored in S3.
     */
    @Transactional
    public AnalysisResponse startLabelDetection(UUID videoId) {
        Video video = videoService.findVideoById(videoId);

        if (video.getStatus() != VideoStatus.UPLOADED && video.getStatus() != VideoStatus.READY) {
            throw new IllegalStateException("Video must be in UPLOADED or READY status to analyze");
        }

        // Build the S3 video reference
        software.amazon.awssdk.services.rekognition.model.S3Object s3Object =
                software.amazon.awssdk.services.rekognition.model.S3Object.builder()
                        .bucket(video.getS3Bucket())
                        .name(video.getS3Key())
                        .build();

        software.amazon.awssdk.services.rekognition.model.Video rekVideo =
                software.amazon.awssdk.services.rekognition.model.Video.builder()
                        .s3Object(s3Object)
                        .build();

        // Build the start request
        StartLabelDetectionRequest.Builder requestBuilder = StartLabelDetectionRequest.builder()
                .video(rekVideo)
                .minConfidence(50F);

        // Add SNS notification if configured
        if (snsTopicArn != null && !snsTopicArn.isEmpty()
                && rekognitionRoleArn != null && !rekognitionRoleArn.isEmpty()) {
            NotificationChannel notificationChannel = NotificationChannel.builder()
                    .snsTopicArn(snsTopicArn)
                    .roleArn(rekognitionRoleArn)
                    .build();
            requestBuilder.notificationChannel(notificationChannel);
        }

        StartLabelDetectionResponse response = rekognitionClient.startLabelDetection(requestBuilder.build());
        String jobId = response.jobId();
        log.info("Started label detection job {} for video {}", jobId, videoId);

        // Update video status
        videoService.updateStatus(videoId, VideoStatus.PROCESSING);

        // Create analysis result record
        AnalysisResult analysisResult = AnalysisResult.builder()
                .video(video)
                .jobId(jobId)
                .analysisType(AnalysisType.LABEL)
                .status(AnalysisStatus.IN_PROGRESS)
                .build();

        analysisResult = analysisResultRepository.save(analysisResult);

        return toResponse(analysisResult);
    }

    /**
     * Check the status of a label detection job and retrieve results if complete.
     */
    @Transactional
    public AnalysisResponse checkAndRetrieveResults(String jobId) {
        AnalysisResult analysisResult = analysisResultRepository.findByJobId(jobId)
                .orElseThrow(() -> new RuntimeException("Analysis result not found for job: " + jobId));

        if (analysisResult.getStatus() == AnalysisStatus.SUCCEEDED) {
            return toResponse(analysisResult);
        }

        GetLabelDetectionRequest request = GetLabelDetectionRequest.builder()
                .jobId(jobId)
                .sortBy(LabelDetectionSortBy.TIMESTAMP)
                .build();

        GetLabelDetectionResponse response = rekognitionClient.getLabelDetection(request);
        VideoJobStatus jobStatus = response.jobStatus();

        if (jobStatus == VideoJobStatus.SUCCEEDED) {
            analysisResult.setStatus(AnalysisStatus.SUCCEEDED);
            analysisResult.setCompletedAt(LocalDateTime.now());

            // Save detected labels
            List<LabelDetection> labelDetections = response.labels();
            for (LabelDetection ld : labelDetections) {
                Label label = ld.label();
                String parentLabelsStr = label.parents().stream()
                        .map(Parent::name)
                        .collect(Collectors.joining(", "));

                DetectedLabel detectedLabel = DetectedLabel.builder()
                        .analysisResult(analysisResult)
                        .labelName(label.name())
                        .confidence(label.confidence().doubleValue())
                        .timestampMillis(ld.timestamp())
                        .parentLabels(parentLabelsStr.isEmpty() ? null : parentLabelsStr)
                        .build();

                detectedLabelRepository.save(detectedLabel);
            }

            // Update video status
            videoService.updateStatus(analysisResult.getVideo().getId(), VideoStatus.READY);
            analysisResultRepository.save(analysisResult);

            log.info("Label detection completed for job {}. Found {} labels", jobId, labelDetections.size());

        } else if (jobStatus == VideoJobStatus.FAILED) {
            analysisResult.setStatus(AnalysisStatus.FAILED);
            analysisResult.setErrorMessage(response.statusMessage());
            analysisResult.setCompletedAt(LocalDateTime.now());
            analysisResultRepository.save(analysisResult);

            videoService.updateStatus(analysisResult.getVideo().getId(), VideoStatus.ERROR);

            log.error("Label detection failed for job {}: {}", jobId, response.statusMessage());
        }

        // Reload with labels
        analysisResult = analysisResultRepository.findByJobId(jobId).orElse(analysisResult);
        return toResponse(analysisResult);
    }

    /**
     * Get all analysis results for a video.
     */
    public List<AnalysisResponse> getAnalysisResults(UUID videoId) {
        return analysisResultRepository.findByVideoId(videoId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get labels detected for a video, sorted by confidence.
     */
    public List<LabelResponse> getLabelsForVideo(UUID videoId) {
        return detectedLabelRepository.findByVideoIdOrderByConfidenceDesc(videoId).stream()
                .map(this::toLabelResponse)
                .collect(Collectors.toList());
    }

    private AnalysisResponse toResponse(AnalysisResult result) {
        List<LabelResponse> labels = detectedLabelRepository.findByAnalysisResultId(result.getId())
                .stream()
                .map(this::toLabelResponse)
                .collect(Collectors.toList());

        return AnalysisResponse.builder()
                .id(result.getId())
                .videoId(result.getVideo().getId())
                .jobId(result.getJobId())
                .analysisType(result.getAnalysisType())
                .status(result.getStatus())
                .startedAt(result.getStartedAt())
                .completedAt(result.getCompletedAt())
                .errorMessage(result.getErrorMessage())
                .labels(labels)
                .build();
    }

    private LabelResponse toLabelResponse(DetectedLabel label) {
        return LabelResponse.builder()
                .id(label.getId())
                .labelName(label.getLabelName())
                .confidence(label.getConfidence())
                .timestampMillis(label.getTimestampMillis())
                .parentLabels(label.getParentLabels())
                .build();
    }
}
