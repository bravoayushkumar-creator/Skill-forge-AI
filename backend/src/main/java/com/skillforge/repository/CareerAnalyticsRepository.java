package com.skillforge.repository;

import com.skillforge.entity.CareerAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CareerAnalyticsRepository extends JpaRepository<CareerAnalytics, Long> {
    Optional<CareerAnalytics> findByStudentProfileId(Long studentProfileId);
}
