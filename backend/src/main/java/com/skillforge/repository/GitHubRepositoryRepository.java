package com.skillforge.repository;

import com.skillforge.entity.GitHubRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GitHubRepositoryRepository extends JpaRepository<GitHubRepository, Long> {
    List<GitHubRepository> findByGitHubProfileId(Long gitHubProfileId);
}
