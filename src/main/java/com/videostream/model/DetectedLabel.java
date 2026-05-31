package com.videostream.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "detected_labels")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetectedLabel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_result_id", nullable = false)
    private AnalysisResult analysisResult;

    @Column(name = "label_name", nullable = false)
    private String labelName;

    @Column
    private Double confidence;

    @Column(name = "timestamp_millis")
    private Long timestampMillis;

    @Column(name = "parent_labels", columnDefinition = "TEXT")
    private String parentLabels;

    @Column(columnDefinition = "TEXT")
    private String instances;
}
