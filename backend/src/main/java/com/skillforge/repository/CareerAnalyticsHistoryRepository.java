package com.skillforge.repository;

import com.skillforge.entity.CareerAnalyticsHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CareerAnalyticsHistoryRepository extends JpaRepository<CareerAnalyticsHistory, Long> {
    List<CareerAnalyticsHistory> findByStudentProfileIdOrderByRecordedAtAsc(Long studentProfileId);

    List<CareerAnalyticsHistory> findByStudentProfileIdOrderByRecordedAtDesc(Long studentProfileId);

    Optional<CareerAnalyticsHistory> findFirstByStudentProfileIdOrderByRecordedAtDesc(Long studentProfileId);
}
