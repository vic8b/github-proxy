package com.vic8b.githubproxy.controller;

import com.vic8b.githubproxy.dto.RepositoryDto;
import com.vic8b.githubproxy.exception.client.GitHubRepositoryNotFoundException;
import com.vic8b.githubproxy.exception.local.LocalRepositoryAlreadyExistsException;
import com.vic8b.githubproxy.exception.local.LocalRepositoryNotFoundException;
import com.vic8b.githubproxy.service.RepositoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class RepositoryControllerTest {
    @Autowired
    MockMvc mvc;
    @MockitoBean
    RepositoryService repositoryService;

    @Test
    void getRepositoryData_WithExistingRepository_AnsweredWithRepositoryData() throws Exception {
        // given
        String owner = "owner";
        String repositoryName = "name";
        RepositoryDto repositoryDto = new RepositoryDto("full-name", null,
                "http://api.github.com/url", 0L, Instant.parse("2026-10-01T12:00:00Z"));
        when(repositoryService.getRepository(owner, repositoryName)).thenReturn(repositoryDto);

        // when + then
        mvc.perform(get("/repositories/{owner}/{repositoryName}", owner, repositoryName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("full-name"))
                .andExpect(jsonPath("$.description").value(nullValue()))
                .andExpect(jsonPath("$.cloneUrl").value("http://api.github.com/url"))
                .andExpect(jsonPath("$.stars").value(0L))
                .andExpect(jsonPath("$.createdAt").value("2026-10-01T12:00:00Z"));
    }

    @Test
    void saveRepositoryData_WithCorrectData_AnsweredWithSavedRepository() throws Exception {
        // given
        String owner = "owner";
        String repositoryName = "name";
        RepositoryDto repositoryDto = new RepositoryDto("full-name", null,
                "http://api.github.com/url", 0L, Instant.parse("2026-10-01T12:00:00Z"));
        when(repositoryService.saveRepository(owner, repositoryName)).thenReturn(repositoryDto);

        // when + then
        mvc.perform(post("/repositories/{owner}/{repositoryName}", owner, repositoryName))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("full-name"))
                .andExpect(jsonPath("$.description").value(nullValue()))
                .andExpect(jsonPath("$.cloneUrl").value("http://api.github.com/url"))
                .andExpect(jsonPath("$.stars").value(0L))
                .andExpect(jsonPath("$.createdAt").value("2026-10-01T12:00:00Z"));
    }

    @Test
    void getLocalRepositoryData_WithExistingLocalRepository_AnsweredWithRepositoryData() throws Exception {
        // given
        String owner = "owner";
        String repositoryName = "name";
        RepositoryDto repositoryDto = new RepositoryDto("full-name", null,
                "http://api.github.com/url", 0L, Instant.parse("2026-10-01T12:00:00Z"));
        when(repositoryService.getLocalRepository(owner, repositoryName)).thenReturn(repositoryDto);

        // when + then
        mvc.perform(get("/local/repositories/{owner}/{repositoryName}", owner, repositoryName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("full-name"))
                .andExpect(jsonPath("$.description").value(nullValue()))
                .andExpect(jsonPath("$.cloneUrl").value("http://api.github.com/url"))
                .andExpect(jsonPath("$.stars").value(0L))
                .andExpect(jsonPath("$.createdAt").value("2026-10-01T12:00:00Z"));
    }

    @Test
    void getRepositoryData_WithNonExistingRepository_AnsweredWithNotFoundStatus() throws Exception {
        // given
        String owner = "owner";
        String repositoryName = "name";
        when(repositoryService.getRepository(owner, repositoryName))
                .thenThrow(new GitHubRepositoryNotFoundException("https://github.com/owner/name.git"));

        // when + then
        mvc.perform(get("/repositories/{owner}/{repositoryName}", owner, repositoryName))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Repository not found: https://github.com/owner/name.git"))
                .andExpect(jsonPath("$.httpCode").value(404))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void saveRepositoryData_WithAlreadySavedRepository_AnsweredWithConflictStatus() throws Exception {
        // given
        String owner = "owner";
        String repositoryName = "name";
        when(repositoryService.saveRepository(owner, repositoryName))
                .thenThrow(new LocalRepositoryAlreadyExistsException(owner, repositoryName));

        // when + then
        mvc.perform(post("/repositories/{owner}/{repositoryName}", owner, repositoryName))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Repository name by owner already exists"))
                .andExpect(jsonPath("$.httpCode").value(409))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getLocalRepositoryData_WithNonExistingRepository_AnsweredWithNotFoundStatus() throws Exception {
        // given
        String owner = "owner";
        String repositoryName = "name";
        when(repositoryService.getLocalRepository(owner, repositoryName))
                .thenThrow(new LocalRepositoryNotFoundException(owner, repositoryName));

        // when + then
        mvc.perform(get("/local/repositories/{owner}/{repositoryName}", owner, repositoryName))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Repository name by owner not found"))
                .andExpect(jsonPath("$.httpCode").value(404))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
