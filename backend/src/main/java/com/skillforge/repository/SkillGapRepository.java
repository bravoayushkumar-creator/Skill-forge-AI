package com.skillforge.repository;

import com.skillforge.entity.SkillGap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SkillGapRepository extends JpaRepository<SkillGap, Long> {
    List<SkillGap> findByStudentProfileId(Long studentProfileId);
    void deleteByStudentProfileId(Long studentProfileId);
}
