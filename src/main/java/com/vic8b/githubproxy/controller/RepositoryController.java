package com.vic8b.githubproxy.controller;

import com.vic8b.githubproxy.dto.GitHubRepositorySummaryDto;
import com.vic8b.githubproxy.service.RepositoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/repositories")
@RequiredArgsConstructor
public class RepositoryController {
    private final RepositoryService repositoryService;

    @GetMapping("/{owner}/{repositoryName}")
    public GitHubRepositorySummaryDto getRepositoryData(@PathVariable String owner, @PathVariable String repositoryName) {
        return repositoryService.getGitHubRepositoryData(owner, repositoryName);
    }
}
