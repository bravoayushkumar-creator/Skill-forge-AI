package com.skillforge.repository;

import com.skillforge.entity.ProjectRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRecommendationRepository extends JpaRepository<ProjectRecommendation, Long> {
    List<ProjectRecommendation> findByStudentProfileId(Long studentProfileId);
}
