package com.skillforge.repository;

import com.skillforge.entity.ResearchFlashcard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResearchFlashcardRepository extends JpaRepository<ResearchFlashcard, Long> {
    List<ResearchFlashcard> findByResearchPaperIdOrderByCreatedAtDesc(Long researchPaperId);
    List<ResearchFlashcard> findByStudentProfileIdOrderByCreatedAtDesc(Long studentProfileId);
}
