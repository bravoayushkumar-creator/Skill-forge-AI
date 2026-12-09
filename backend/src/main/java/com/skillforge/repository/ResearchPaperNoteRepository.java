package com.skillforge.repository;

import com.skillforge.entity.ResearchPaperNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResearchPaperNoteRepository extends JpaRepository<ResearchPaperNote, Long> {
    List<ResearchPaperNote> findByResearchPaperIdOrderByCreatedAtDesc(Long researchPaperId);
    List<ResearchPaperNote> findByStudentProfileIdOrderByCreatedAtDesc(Long studentProfileId);
}
