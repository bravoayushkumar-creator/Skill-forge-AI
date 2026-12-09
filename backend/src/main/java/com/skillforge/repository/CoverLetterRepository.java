package com.skillforge.repository;

import com.skillforge.entity.CoverLetter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CoverLetterRepository extends JpaRepository<CoverLetter, Long> {
    List<CoverLetter> findByStudentProfileIdOrderByCreatedAtDesc(Long studentProfileId);
}
