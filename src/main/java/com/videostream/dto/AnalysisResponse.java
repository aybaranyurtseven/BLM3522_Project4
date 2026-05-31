package com.videostream.dto;

import com.videostream.model.AnalysisStatus;
import com.videostream.model.AnalysisType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class AnalysisResponse {
    private UUID id;
    private UUID videoId;
    private String jobId;
    private AnalysisType analysisType;
    private AnalysisStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String errorMessage;
    private List<LabelResponse> labels;
}
