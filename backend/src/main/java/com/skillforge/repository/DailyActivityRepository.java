package com.skillforge.repository;

import com.skillforge.entity.DailyActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DailyActivityRepository extends JpaRepository<DailyActivity, Long> {
    List<DailyActivity> findByStudentProfileIdOrderByActivityDateDesc(Long studentProfileId);
}
