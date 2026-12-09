package com.vic8b.githubproxy.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.vic8b.githubproxy.dto.GitHubResponseDto;
import com.vic8b.githubproxy.exception.client.GitHubRepositoryNotFoundException;
import feign.RetryableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@EnableWireMock(@ConfigureWireMock(name = "github", filesUnderClasspath = "wiremock/github",
        baseUrlProperties = "github.api.url"))
class GitHubClientTest {
    @InjectWireMock("github")
    WireMockServer wireMock;

    @Autowired
    GitHubClient gitHubClient;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void getRepositoryData_WithExistingRepository_ReturnsRepository() {
        // given + when
        GitHubResponseDto response = gitHubClient.getRepositoryData("vic8b", "medical-clinic");

        // then
        assertAll(
                () -> assertThat(response.fullName()).isEqualTo("vic8b/medical-clinic"),
                () -> assertThat(response.description()).isNull(),
                () -> assertThat(response.cloneUrl()).isEqualTo("https://github.com/vic8b/medical-clinic.git"),
                () -> assertThat(response.stargazersCount()).isEqualTo(0L),
                () -> assertThat(response.createdAt()).isEqualTo(Instant.parse("2026-10-01T12:00:00Z"))
        );
    }

    @Test
    void getRepositoryData_WithUnavailableServer_ThrownRetryableException() {
        // given
        wireMock.stubFor(get(urlEqualTo("/repos/vic8b/medical-clinic"))
                .willReturn(serviceUnavailable()));

        // when + then
        assertThatThrownBy(() -> gitHubClient.getRepositoryData("vic8b", "medical-clinic"))
                .isInstanceOf(RetryableException.class);
    }

    @Test
    void getRepositoryData_WithNotExistingRepository_ThrownGitHubRepositoryNotFoundException() {
        // given
        wireMock.stubFor(get(urlEqualTo("/repos/vic8b/medical-clinic"))
                .willReturn(notFound()));

        // when + then
        assertThatThrownBy(() -> gitHubClient.getRepositoryData("vic8b", "medical-clinic"))
                .isInstanceOf(GitHubRepositoryNotFoundException.class);
    }

    @Test
    void getRepositoryData_WithNotExistingRepository_ThrownRetryableException() {
        // given
        wireMock.stubFor(get(urlEqualTo("/repos/vic8b/medical-clinic"))
                .willReturn(serviceUnavailable()));

        // when + then
        assertThatThrownBy(() -> gitHubClient.getRepositoryData("vic8b", "medical-clinic"))
                .isInstanceOf(RetryableException.class);
    }

    @Test
    void getRepositoryData_WithExhaustedRetryAttempts_ThrownRetryableException() {
        // given
        String path = "/repos/vic8b/medical-clinic";
        wireMock.stubFor(get(urlEqualTo(path))
                .willReturn(serviceUnavailable()));

        // when + then
        assertThatThrownBy(() -> gitHubClient.getRepositoryData("vic8b", "medical-clinic"))
                .isInstanceOf(RetryableException.class);
        wireMock.verify(3, getRequestedFor(urlEqualTo(path)));
    }

    @Test
    void getRepositoryData_OnThirdAttempt_ReturnsRepository() {
        // given
        String path = "/repos/vic8b/medical-clinic";
        wireMock.stubFor(get(urlEqualTo(path)).inScenario("retry")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second-attempt"));
        wireMock.stubFor(get(urlEqualTo(path)).inScenario("retry")
                .whenScenarioStateIs("second-attempt")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("third-attempt"));
        wireMock.stubFor(get(urlEqualTo(path)).inScenario("retry")
                .whenScenarioStateIs("third-attempt")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("repos/repo-data.json")));

        // when
        GitHubResponseDto response = gitHubClient.getRepositoryData("vic8b", "medical-clinic");

        // then
        assertAll(
                () -> assertThat(response.fullName()).isEqualTo("vic8b/medical-clinic"),
                () -> assertThat(response.description()).isNull(),
                () -> assertThat(response.cloneUrl()).isEqualTo("https://github.com/vic8b/medical-clinic.git"),
                () -> assertThat(response.stargazersCount()).isEqualTo(0L),
                () -> assertThat(response.createdAt()).isEqualTo(Instant.parse("2026-10-01T12:00:00Z"))
        );
        wireMock.verify(3, getRequestedFor(urlEqualTo(path)));
    }
}
