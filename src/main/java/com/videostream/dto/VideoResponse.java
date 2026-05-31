package com.videostream.dto;

import com.videostream.model.VideoStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class VideoResponse {
    private UUID id;
    private String title;
    private String description;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private Integer durationSeconds;
    private VideoStatus status;
    private String thumbnailUrl;
    private String streamUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
