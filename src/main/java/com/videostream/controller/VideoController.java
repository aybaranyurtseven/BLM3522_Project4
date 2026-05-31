package com.videostream.controller;

import com.videostream.dto.UploadUrlResponse;
import com.videostream.dto.VideoResponse;
import com.videostream.dto.VideoUploadRequest;
import com.videostream.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
@Tag(name = "Video Management", description = "Video upload, listing, and management APIs")
public class VideoController {

    private final VideoService videoService;

    @PostMapping("/upload-url")
    @Operation(summary = "Get a pre-signed URL for video upload")
    public ResponseEntity<UploadUrlResponse> getUploadUrl(
            @Valid @RequestBody VideoUploadRequest request) {
        return ResponseEntity.ok(videoService.createUploadUrl(request));
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "Confirm that video upload is complete")
    public ResponseEntity<VideoResponse> confirmUpload(@PathVariable UUID id) {
        return ResponseEntity.ok(videoService.confirmUpload(id));
    }

    @GetMapping
    @Operation(summary = "List all videos with pagination")
    public ResponseEntity<Page<VideoResponse>> getAllVideos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(videoService.getAllVideos(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get video details by ID")
    public ResponseEntity<VideoResponse> getVideo(@PathVariable UUID id) {
        return ResponseEntity.ok(videoService.getVideo(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a video")
    public ResponseEntity<Void> deleteVideo(@PathVariable UUID id) {
        videoService.deleteVideo(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        return ResponseEntity.ok(videoService.getStatistics());
    }
}
