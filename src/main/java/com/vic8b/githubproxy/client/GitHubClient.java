package com.vic8b.githubproxy.client;

import com.vic8b.githubproxy.dto.GitHubRepositorySummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "GitHubClient", url = "https://api.github.com")
public interface GitHubClient {
    @GetMapping("/repos/{owner}/{repositoryName}")
    GitHubRepositorySummaryDto getRepositoryData(@PathVariable String owner, @PathVariable String repositoryName);
}
