package com.skillforge.repository;

import com.skillforge.entity.GitHubProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface GitHubProfileRepository extends JpaRepository<GitHubProfile, Long> {
    Optional<GitHubProfile> findByStudentProfileId(Long studentProfileId);
    Optional<GitHubProfile> findByUsername(String username);
}
