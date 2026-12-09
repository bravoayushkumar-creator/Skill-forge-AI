package com.skillforge.repository;

import com.skillforge.entity.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {
    List<UserAchievement> findByStudentProfileId(Long studentProfileId);
    boolean existsByStudentProfileIdAndAchievementId(Long studentProfileId, Long achievementId);
}
