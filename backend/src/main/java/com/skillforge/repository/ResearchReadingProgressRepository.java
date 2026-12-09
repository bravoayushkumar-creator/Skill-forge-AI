package com.skillforge.repository;

import com.skillforge.entity.ResearchReadingProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResearchReadingProgressRepository extends JpaRepository<ResearchReadingProgress, Long> {
    Optional<ResearchReadingProgress> findByResearchPaperId(Long researchPaperId);
}
