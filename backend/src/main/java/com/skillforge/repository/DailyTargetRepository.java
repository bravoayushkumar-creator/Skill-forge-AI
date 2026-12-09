package com.skillforge.repository;

import com.skillforge.entity.DailyTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface DailyTargetRepository extends JpaRepository<DailyTarget, Long> {
    List<DailyTarget> findByStudentProfileId(Long studentProfileId);
    List<DailyTarget> findByStudentProfileIdAndTargetDate(Long studentProfileId, LocalDate targetDate);
}
