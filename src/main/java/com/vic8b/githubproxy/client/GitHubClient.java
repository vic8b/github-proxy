package com.vic8b.githubproxy.client;

import com.vic8b.githubproxy.client.fallback.GitHubClientFallbackFactory;
import com.vic8b.githubproxy.config.FeignGitHubClientConfig;
import com.vic8b.githubproxy.dto.GitHubResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "GitHubClient", configuration = FeignGitHubClientConfig.class,
        fallbackFactory = GitHubClientFallbackFactory.class)
public interface GitHubClient {
    @GetMapping("/{owner}/{repositoryName}")
    GitHubResponseDto getRepositoryData(@PathVariable String owner, @PathVariable String repositoryName);
}
