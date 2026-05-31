package com.videostream.controller;

import com.videostream.dto.AnalysisResponse;
import com.videostream.dto.LabelResponse;
import com.videostream.service.RekognitionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
@Tag(name = "Video Analysis", description = "AWS Rekognition video analysis APIs")
public class AnalysisController {

    private final RekognitionService rekognitionService;

    @PostMapping("/{id}/analyze")
    @Operation(summary = "Start video label detection analysis")
    public ResponseEntity<AnalysisResponse> startAnalysis(@PathVariable UUID id) {
        return ResponseEntity.ok(rekognitionService.startLabelDetection(id));
    }

    @GetMapping("/{id}/analysis")
    @Operation(summary = "Get all analysis results for a video")
    public ResponseEntity<List<AnalysisResponse>> getAnalysisResults(@PathVariable UUID id) {
        return ResponseEntity.ok(rekognitionService.getAnalysisResults(id));
    }

    @GetMapping("/{id}/labels")
    @Operation(summary = "Get detected labels for a video")
    public ResponseEntity<List<LabelResponse>> getLabels(@PathVariable UUID id) {
        return ResponseEntity.ok(rekognitionService.getLabelsForVideo(id));
    }

    @GetMapping("/analysis/{jobId}/status")
    @Operation(summary = "Check analysis job status and retrieve results")
    public ResponseEntity<AnalysisResponse> checkJobStatus(@PathVariable String jobId) {
        return ResponseEntity.ok(rekognitionService.checkAndRetrieveResults(jobId));
    }
}
