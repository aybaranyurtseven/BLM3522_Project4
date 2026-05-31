package com.videostream.repository;

import com.videostream.model.DetectedLabel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DetectedLabelRepository extends JpaRepository<DetectedLabel, UUID> {
    List<DetectedLabel> findByAnalysisResultId(UUID analysisResultId);

    @Query("SELECT DISTINCT d.labelName FROM DetectedLabel d " +
           "JOIN d.analysisResult ar WHERE ar.video.id = :videoId " +
           "ORDER BY d.labelName")
    List<String> findDistinctLabelNamesByVideoId(UUID videoId);

    @Query("SELECT d FROM DetectedLabel d " +
           "JOIN d.analysisResult ar WHERE ar.video.id = :videoId " +
           "ORDER BY d.confidence DESC")
    List<DetectedLabel> findByVideoIdOrderByConfidenceDesc(UUID videoId);
}
