package com.vic8b.githubproxy.service;

import com.vic8b.githubproxy.client.GitHubClient;
import com.vic8b.githubproxy.dto.GitHubResponseDto;
import com.vic8b.githubproxy.dto.RepositoryDto;
import com.vic8b.githubproxy.exception.client.GitHubRepositoryNotFoundException;
import com.vic8b.githubproxy.exception.local.LocalRepositoryAlreadyExistsException;
import com.vic8b.githubproxy.exception.local.LocalRepositoryNotFoundException;
import com.vic8b.githubproxy.mapper.RepositoryMapper;
import com.vic8b.githubproxy.model.GitHubRepositoryEntity;
import com.vic8b.githubproxy.repository.GitHubDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepositoryServiceTest {
    GitHubDataRepository gitHubDataRepository;
    GitHubClient gitHubClient;
    RepositoryMapper repositoryMapper;
    RepositoryService repositoryService;

    @BeforeEach
    void setup() {
        gitHubDataRepository = Mockito.mock(GitHubDataRepository.class);
        gitHubClient = Mockito.mock(GitHubClient.class);
        repositoryMapper = Mappers.getMapper(RepositoryMapper.class);
        repositoryService = new RepositoryService(gitHubDataRepository, gitHubClient, repositoryMapper);
    }

    @Test
    void getRepository_WithExistingRepository_ReturnedRepositoryDataDto() {
        // given
        String owner = "vic8b";
        String repositoryName = "medical-clinic";
        Instant creationDate = Instant.parse("2026-10-01T12:00:00Z");
        GitHubResponseDto response = new GitHubResponseDto(repositoryName, null,
                "http://api.github.com/url", 0L, creationDate);
        when(gitHubClient.getRepositoryData(owner, repositoryName)).thenReturn(response);

        // when
        RepositoryDto foundRepository = repositoryService.getRepository(owner, repositoryName);

        // then
        assertAll(
                () -> assertThat(foundRepository.fullName()).isEqualTo("medical-clinic"),
                () -> assertThat(foundRepository.description()).isNull(),
                () -> assertThat(foundRepository.cloneUrl()).isEqualTo("http://api.github.com/url"),
                () -> assertThat(foundRepository.stars()).isEqualTo(0L),
                () -> assertThat(foundRepository.createdAt()).isEqualTo(Instant.parse("2026-10-01T12:00:00Z"))
        );
        verify(gitHubClient).getRepositoryData(owner, repositoryName);
    }

    @Test
    void saveRepositoryData_WithExistingRepository_ReturnedRepositoryDto() {
        // given
        String owner = "vic8b";
        String repositoryName = "medical-clinic";
        Instant creationDate = Instant.parse("2026-10-01T12:00:00Z");
        GitHubResponseDto response = new GitHubResponseDto(repositoryName, null,
                "http://api.github.com/url", 0L, creationDate);
        GitHubRepositoryEntity savedEntity = new GitHubRepositoryEntity(1L, owner, repositoryName,
                "medical-clinic", null, "http://api.github.com/url", 0L, creationDate);
        when(gitHubDataRepository.existsByOwnerAndRepositoryName(owner, repositoryName)).thenReturn(false);
        when(gitHubClient.getRepositoryData(owner, repositoryName)).thenReturn(response);
        when(gitHubDataRepository.save(any(GitHubRepositoryEntity.class))).thenReturn(savedEntity);

        // when
        RepositoryDto savedRepository = repositoryService.saveRepository(owner, repositoryName);

        // then
        assertAll(
                () -> assertThat(savedRepository.fullName()).isEqualTo("medical-clinic"),
                () -> assertThat(savedRepository.description()).isNull(),
                () -> assertThat(savedRepository.cloneUrl()).isEqualTo("http://api.github.com/url"),
                () -> assertThat(savedRepository.stars()).isEqualTo(0L),
                () -> assertThat(savedRepository.createdAt()).isEqualTo(Instant.parse("2026-10-01T12:00:00Z"))
        );
        verify(gitHubDataRepository).save(any(GitHubRepositoryEntity.class));
    }

    @Test
    void getLocalRepository_WithExistingRepository_ReturnedRepositoryDataDto() {
        // given
        String owner = "vic8b";
        String repositoryName = "medical-clinic";
        GitHubRepositoryEntity savedRepository = new GitHubRepositoryEntity(1L, owner, repositoryName,
                "medical-clinic", null, "http://api.github.com/url",
                0L, Instant.parse("2026-10-01T12:00:00Z"));
        when(gitHubDataRepository.findByOwnerAndRepositoryName(owner, repositoryName)).thenReturn(Optional.of(savedRepository));

        // when
        RepositoryDto returnedRepository = repositoryService.getLocalRepository(owner, repositoryName);

        // then
        assertAll(
                () -> assertThat(returnedRepository.fullName()).isEqualTo("medical-clinic"),
                () -> assertThat(returnedRepository.description()).isNull(),
                () -> assertThat(returnedRepository.cloneUrl()).isEqualTo("http://api.github.com/url"),
                () -> assertThat(returnedRepository.stars()).isEqualTo(0L),
                () -> assertThat(returnedRepository.createdAt()).isEqualTo(Instant.parse("2026-10-01T12:00:00Z"))
        );
        verify(gitHubDataRepository).findByOwnerAndRepositoryName(owner, repositoryName);
    }

    @Test
    void getRepository_WithNotExistingRepository_ThrownGitHubRepositoryNotFoundException() {
        // given
        String notExistingOwner = "vic8b";
        String notExistingRepositoryName = "medical-clinic";
        when(gitHubClient.getRepositoryData(notExistingOwner, notExistingRepositoryName))
                .thenThrow(GitHubRepositoryNotFoundException.class);

        // when + then
        assertThatThrownBy(() -> repositoryService.getRepository(notExistingOwner, notExistingRepositoryName))
                .isInstanceOf(GitHubRepositoryNotFoundException.class);
    }

    @Test
    void saveRepository_WithExistingRepository_ThrownLocalRepositoryAlreadyExistsException() {
        // when
        String owner = "vic8b";
        String repositoryName = "medical-clinic";
        when(gitHubDataRepository.existsByOwnerAndRepositoryName(owner, repositoryName)).thenReturn(true);

        // when + then
        assertThatThrownBy(() -> repositoryService.saveRepository(owner, repositoryName))
                .isInstanceOf(LocalRepositoryAlreadyExistsException.class)
                .hasMessage("Repository medical-clinic by vic8b already exists");
        verifyNoInteractions(gitHubClient);
        verify(gitHubDataRepository, never()).save(any(GitHubRepositoryEntity.class));
    }

    @Test
    void getLocalRepository_WithNotExistingRepository_ThrownLocalRepositoryNotFoundException() {
        // given
        String notExistingOwner = "vic8b";
        String notExistingRepositoryName = "medical-clinic";
        when(gitHubDataRepository.findByOwnerAndRepositoryName(notExistingOwner, notExistingRepositoryName))
                .thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> repositoryService.getLocalRepository(notExistingOwner, notExistingRepositoryName))
                .isInstanceOf(LocalRepositoryNotFoundException.class)
                .hasMessage("Repository medical-clinic by vic8b not found");
    }
}
