package com.videostream.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class UploadUrlResponse {
    private UUID videoId;
    private String uploadUrl;
    private String s3Key;
}
