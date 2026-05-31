package com.videostream.repository;

import com.videostream.model.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, UUID> {
    List<AnalysisResult> findByVideoId(UUID videoId);
    Optional<AnalysisResult> findByJobId(String jobId);
}
