package com.skillforge.repository;

import com.skillforge.entity.ResearchPaperAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ResearchPaperAnalysisRepository extends JpaRepository<ResearchPaperAnalysis, Long> {
    Optional<ResearchPaperAnalysis> findByResearchPaperId(Long researchPaperId);
}
