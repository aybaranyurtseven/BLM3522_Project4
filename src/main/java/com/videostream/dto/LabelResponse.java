package com.videostream.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class LabelResponse {
    private UUID id;
    private String labelName;
    private Double confidence;
    private Long timestampMillis;
    private String parentLabels;
}
