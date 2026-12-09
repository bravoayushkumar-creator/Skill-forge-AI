package com.skillforge.repository;

import com.skillforge.entity.ThemePreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ThemePreferenceRepository extends JpaRepository<ThemePreference, Long> {
    Optional<ThemePreference> findByUserId(Long userId);
}
