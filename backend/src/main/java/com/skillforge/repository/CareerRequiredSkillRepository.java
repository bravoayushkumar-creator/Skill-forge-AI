package com.skillforge.repository;

import com.skillforge.entity.CareerRequiredSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CareerRequiredSkillRepository extends JpaRepository<CareerRequiredSkill, Long> {
    List<CareerRequiredSkill> findByCareerRoleId(Long careerRoleId);
}
