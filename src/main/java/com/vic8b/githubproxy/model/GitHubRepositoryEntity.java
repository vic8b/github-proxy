package com.vic8b.githubproxy.model;

import com.vic8b.githubproxy.dto.GitHubResponseDto;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "repositories",
        uniqueConstraints = @UniqueConstraint(name = "uk_repository_owner_name", columnNames = {"owner", "repository_name"}))
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GitHubRepositoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String owner;
    @Column(nullable = false)
    private String repositoryName;
    @Column(nullable = false)
    private String fullName;
    @Column
    private String description;
    @Column(nullable = false)
    private String cloneUrl;
    @Column(nullable = false)
    private Long stargazersCount;
    @Column(nullable = false)
    private Instant createdAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GitHubRepositoryEntity other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public void updateData(GitHubResponseDto responseData) {
        this.fullName = responseData.fullName();
        this.description = responseData.description();
        this.cloneUrl = responseData.cloneUrl();
        this.stargazersCount = responseData.stargazersCount();
        this.createdAt = responseData.createdAt();
    }
}
