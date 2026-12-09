package com.skillforge.repository;

import com.skillforge.entity.ResearchBookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResearchBookmarkRepository extends JpaRepository<ResearchBookmark, Long> {
    List<ResearchBookmark> findByResearchPaperIdOrderByCreatedAtDesc(Long researchPaperId);
    List<ResearchBookmark> findByStudentProfileIdOrderByCreatedAtDesc(Long studentProfileId);
}
