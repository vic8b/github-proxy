package com.vic8b.githubproxy.repository;

import com.vic8b.githubproxy.model.GitHubRepositoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GitHubDataRepository extends JpaRepository<GitHubRepositoryEntity, Long> {
    Optional<GitHubRepositoryEntity> findByOwnerAndRepositoryName(String owner, String repositoryName);
    boolean existsByOwnerAndRepositoryName(String owner, String repositoryName);
}
