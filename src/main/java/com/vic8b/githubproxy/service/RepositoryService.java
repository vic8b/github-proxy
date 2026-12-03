package com.vic8b.githubproxy.service;

import com.vic8b.githubproxy.client.GitHubClient;
import com.vic8b.githubproxy.dto.GitHubRepositorySummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RepositoryService {
    private final GitHubClient gitHubClient;

    public GitHubRepositorySummaryDto getGitHubRepositoryData(String owner, String repositoryName) {
        return gitHubClient.getRepositoryData(owner, repositoryName);
    }
}
