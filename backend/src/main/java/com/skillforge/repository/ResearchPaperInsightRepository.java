package com.skillforge.repository;

import com.skillforge.entity.ResearchPaperInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResearchPaperInsightRepository extends JpaRepository<ResearchPaperInsight, Long> {
    List<ResearchPaperInsight> findByResearchPaperIdOrderByCreatedAtDesc(Long researchPaperId);
    List<ResearchPaperInsight> findByStudentProfileIdOrderByCreatedAtDesc(Long studentProfileId);
}
