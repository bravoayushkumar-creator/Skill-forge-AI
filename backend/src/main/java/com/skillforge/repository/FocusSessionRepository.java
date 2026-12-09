package com.skillforge.repository;

import com.skillforge.entity.FocusSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FocusSessionRepository extends JpaRepository<FocusSession, Long> {
    List<FocusSession> findByStudentProfileIdOrderByCompletedAtDesc(Long studentProfileId);
    List<FocusSession> findByStudentProfileIdAndCompletedAtAfterOrderByCompletedAtDesc(Long studentProfileId, LocalDateTime after);
}
