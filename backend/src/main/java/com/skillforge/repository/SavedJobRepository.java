package com.skillforge.repository;

import com.skillforge.entity.SavedJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
    List<SavedJob> findByStudentProfileIdOrderByUpdatedAtDesc(Long studentProfileId);
    Optional<SavedJob> findByStudentProfileIdAndTitleIgnoreCaseAndCompanyIgnoreCase(Long studentProfileId, String title, String company);
}
