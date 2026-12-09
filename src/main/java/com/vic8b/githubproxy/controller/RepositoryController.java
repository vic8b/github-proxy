package com.vic8b.githubproxy.controller;

import com.vic8b.githubproxy.dto.RepositoryDataDto;
import com.vic8b.githubproxy.service.RepositoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class RepositoryController {
    private final RepositoryService repositoryService;

    @GetMapping("/repositories/{owner}/{repositoryName}")
    public RepositoryDataDto getRepositoryData(@PathVariable String owner, @PathVariable String repositoryName) {
        return repositoryService.getRepository(owner, repositoryName);
    }

    @PostMapping("/repositories/{owner}/{repositoryName}")
    @ResponseStatus(HttpStatus.CREATED)
    public RepositoryDataDto saveRepositoryData(@PathVariable String owner, @PathVariable String repositoryName) {
        return repositoryService.saveRepository(owner, repositoryName);
    }

    @GetMapping("/local/repositories/{owner}/{repositoryName}")
    public RepositoryDataDto getLocalRepositoryData(@PathVariable String owner, @PathVariable String repositoryName) {
        return repositoryService.getSavedRepository(owner, repositoryName);
    }

    @PutMapping("/repositories/{owner}/{repositoryName}")
    public RepositoryDataDto updateLocalRepositoryData(@PathVariable String owner, @PathVariable String repositoryName) {
        return repositoryService.updateLocalRepository(owner, repositoryName);
    }

    @DeleteMapping("/repositories/{owner}/{repositoryName}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeLocalRepositoryData(@PathVariable String owner, @PathVariable String repositoryName) {
        repositoryService.deleteLocalRepository(owner, repositoryName);
    }
}
