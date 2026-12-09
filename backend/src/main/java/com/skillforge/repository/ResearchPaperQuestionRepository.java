package com.skillforge.repository;

import com.skillforge.entity.ResearchPaperQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResearchPaperQuestionRepository extends JpaRepository<ResearchPaperQuestion, Long> {
    List<ResearchPaperQuestion> findByResearchPaperIdOrderByCreatedAtDesc(Long researchPaperId);
    List<ResearchPaperQuestion> findByStudentProfileIdOrderByCreatedAtDesc(Long studentProfileId);
}
