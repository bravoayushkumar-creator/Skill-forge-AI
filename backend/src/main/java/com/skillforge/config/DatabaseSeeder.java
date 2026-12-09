package com.skillforge.config;

import com.skillforge.entity.Achievement;
import com.skillforge.entity.Role;
import com.skillforge.entity.UserRole;
import com.skillforge.repository.AchievementRepository;
import com.skillforge.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AchievementRepository achievementRepository;

    @Override
    public void run(String... args) throws Exception {
        seedRoles();
        seedAchievements();
    }

    private void seedRoles() {
        for (UserRole roleName : UserRole.values()) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = new Role();
                role.setName(roleName);
                roleRepository.save(role);
            }
        }
    }

    private void seedAchievements() {
        createAchievementIfMissing("FIRST_RESUME", "Resume Pioneer", "Uploaded your first resume PDF for parsing and analysis.", 100);
        createAchievementIfMissing("FIRST_PROJECT", "Builder Graduate", "Successfully marked your first recommended portfolio project as completed.", 150);
        createAchievementIfMissing("FIRST_INTERVIEW", "Mock Champion", "Completed your first mock technical or behavioral interview session.", 150);
        createAchievementIfMissing("STREAK_7_DAY", "Daily Devotee", "Achieved a continuous consistency streak of 7 active days.", 200);
        createAchievementIfMissing("LEVEL_5", "Skill Forge Master", "Reached Level 5 in gamification experience leveling.", 300);
    }

    private void createAchievementIfMissing(String code, String title, String description, int xpReward) {
        if (achievementRepository.findByCode(code).isEmpty()) {
            Achievement ach = Achievement.builder()
                    .code(code)
                    .title(title)
                    .description(description)
                    .xpReward(xpReward)
                    .badgeIconUrl("/assets/badges/" + code.toLowerCase() + ".svg")
                    .build();
            achievementRepository.save(ach);
        }
    }
}
