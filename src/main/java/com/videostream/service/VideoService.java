package com.videostream.service;

import com.videostream.dto.*;
import com.videostream.exception.VideoNotFoundException;
import com.videostream.model.Video;
import com.videostream.model.VideoStatus;
import com.videostream.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoService {

    private final VideoRepository videoRepository;
    private final S3Service s3Service;

    /**
     * Generate a pre-signed upload URL and create a PENDING video record.
     */
    @Transactional
    public UploadUrlResponse createUploadUrl(VideoUploadRequest request) {
        String s3Key = s3Service.generateS3Key(request.getFileName());
        String uploadUrl = s3Service.generateUploadUrl(s3Key, request.getContentType());

        Video video = Video.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .fileName(request.getFileName())
                .s3Key(s3Key)
                .s3Bucket(s3Service.getBucketName())
                .contentType(request.getContentType())
                .fileSize(request.getFileSize())
                .status(VideoStatus.PENDING)
                .build();

        video = videoRepository.save(video);
        log.info("Created video record {} with S3 key: {}", video.getId(), s3Key);

        return UploadUrlResponse.builder()
                .videoId(video.getId())
                .uploadUrl(uploadUrl)
                .s3Key(s3Key)
                .build();
    }

    /**
     * Confirm that a video upload has completed.
     */
    @Transactional
    public VideoResponse confirmUpload(UUID videoId) {
        Video video = findVideoById(videoId);

        if (video.getStatus() != VideoStatus.PENDING) {
            throw new IllegalStateException("Video is not in PENDING status");
        }

        // Verify the file exists in S3
        if (!s3Service.fileExists(video.getS3Key())) {
            throw new IllegalStateException("Video file not found in S3");
        }

        video.setStatus(VideoStatus.UPLOADED);

        // Generate a stream URL for playback
        String streamUrl = s3Service.generateDownloadUrl(video.getS3Key());
        video.setStreamUrl(streamUrl);

        video = videoRepository.save(video);
        log.info("Upload confirmed for video: {}", videoId);

        return toResponse(video);
    }

    /**
     * Get all videos with pagination.
     */
    public Page<VideoResponse> getAllVideos(Pageable pageable) {
        return videoRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toResponse);
    }

    /**
     * Get a single video by ID.
     */
    public VideoResponse getVideo(UUID videoId) {
        Video video = findVideoById(videoId);
        // Refresh stream URL if video is uploaded/ready
        if (video.getStatus() == VideoStatus.UPLOADED || video.getStatus() == VideoStatus.READY) {
            video.setStreamUrl(s3Service.generateDownloadUrl(video.getS3Key()));
        }
        return toResponse(video);
    }

    /**
     * Delete a video and its S3 file.
     */
    @Transactional
    public void deleteVideo(UUID videoId) {
        Video video = findVideoById(videoId);
        s3Service.deleteFile(video.getS3Key());
        videoRepository.delete(video);
        log.info("Deleted video: {}", videoId);
    }

    /**
     * Update video status.
     */
    @Transactional
    public void updateStatus(UUID videoId, VideoStatus status) {
        Video video = findVideoById(videoId);
        video.setStatus(status);
        videoRepository.save(video);
    }

    /**
     * Get dashboard statistics.
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalVideos", videoRepository.count());
        stats.put("pendingVideos", videoRepository.countByStatus(VideoStatus.PENDING));
        stats.put("uploadedVideos", videoRepository.countByStatus(VideoStatus.UPLOADED));
        stats.put("processingVideos", videoRepository.countByStatus(VideoStatus.PROCESSING));
        stats.put("readyVideos", videoRepository.countByStatus(VideoStatus.READY));
        stats.put("errorVideos", videoRepository.countByStatus(VideoStatus.ERROR));
        return stats;
    }

    public Video findVideoById(UUID videoId) {
        return videoRepository.findById(videoId)
                .orElseThrow(() -> new VideoNotFoundException("Video not found: " + videoId));
    }

    private VideoResponse toResponse(Video video) {
        return VideoResponse.builder()
                .id(video.getId())
                .title(video.getTitle())
                .description(video.getDescription())
                .fileName(video.getFileName())
                .contentType(video.getContentType())
                .fileSize(video.getFileSize())
                .durationSeconds(video.getDurationSeconds())
                .status(video.getStatus())
                .thumbnailUrl(video.getThumbnailUrl())
                .streamUrl(video.getStreamUrl())
                .createdAt(video.getCreatedAt())
                .updatedAt(video.getUpdatedAt())
                .build();
    }
}
