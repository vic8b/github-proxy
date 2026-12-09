package com.vic8b.githubproxy.service;

import com.vic8b.githubproxy.client.GitHubClient;
import com.vic8b.githubproxy.dto.GitHubResponseDto;
import com.vic8b.githubproxy.dto.RepositoryDataDto;
import com.vic8b.githubproxy.exception.local.LocalRepositoryAlreadyExistsException;
import com.vic8b.githubproxy.exception.local.LocalRepositoryNotFoundException;
import com.vic8b.githubproxy.mapper.RepositoryMapper;
import com.vic8b.githubproxy.model.GitHubRepositoryEntity;
import com.vic8b.githubproxy.repository.GitHubDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RepositoryService {
    private final GitHubDataRepository gitHubDataRepository;
    private final GitHubClient gitHubClient;
    private final RepositoryMapper repositoryMapper;

    public RepositoryDataDto getRepository(String owner, String repositoryName) {
        log.info("Finding repository with name {} and owner {}", repositoryName, owner);
        GitHubResponseDto repositoryData = gitHubClient.getRepositoryData(owner, repositoryName);
        log.info("Found repository {} by {}", repositoryName, owner);
        return repositoryMapper.toDto(repositoryData);
    }

    @Transactional
    public RepositoryDataDto saveRepository(String owner, String repositoryName) {
        log.info("Saving repository {} by {} data", repositoryName, owner);
        validateRepositoryDoesNotExist(owner, repositoryName);
        GitHubResponseDto repositoryData = gitHubClient.getRepositoryData(owner, repositoryName);
        gitHubDataRepository.save(repositoryMapper.toEntity(repositoryData, owner, repositoryName));
        log.info("Local data saved for repository {} by {}", repositoryName, owner);
        return repositoryMapper.toDto(repositoryData);
    }

    public RepositoryDataDto getSavedRepository(String owner, String repositoryName) {
        log.info("Finding local repository data for repository {} by {}", repositoryName, owner);
        return repositoryMapper.toDto(findRepositoryByNameAndOwnerOrThrow(owner, repositoryName));
    }

    public RepositoryDataDto updateLocalRepository(String owner, String repositoryName) {
        log.info("Updating local repository data for repository {} by {}", repositoryName, owner);
        GitHubRepositoryEntity localRepository = findRepositoryByNameAndOwnerOrThrow(owner, repositoryName);
        GitHubResponseDto gitHubResponse = gitHubClient.getRepositoryData(owner, repositoryName);
        localRepository.updateData(gitHubResponse);
        gitHubDataRepository.save(localRepository);
        log.info("Local data updated for repository {} by {}", repositoryName, owner);
        return repositoryMapper.toDto(localRepository);
    }

    public void deleteLocalRepository(String owner, String repositoryName) {
        log.info("Removing repository {} by {}", repositoryName, owner);
        GitHubRepositoryEntity repository = findRepositoryByNameAndOwnerOrThrow(owner, repositoryName);
        gitHubDataRepository.delete(repository);
        log.info("Repository {} by {} has been removed", repositoryName, owner);
    }

    private GitHubRepositoryEntity findRepositoryByNameAndOwnerOrThrow(String owner, String repositoryName) {
        return gitHubDataRepository.findByOwnerAndRepositoryName(owner, repositoryName)
                .orElseThrow(() -> new LocalRepositoryNotFoundException(owner, repositoryName));
    }

    private void validateRepositoryDoesNotExist(String owner, String repositoryName) {
        if (gitHubDataRepository.existsByOwnerAndRepositoryName(owner, repositoryName)) {
            throw new LocalRepositoryAlreadyExistsException(owner, repositoryName);
        }
    }
}
