package com.vic8b.githubproxy.client.fallback;

import com.vic8b.githubproxy.client.GitHubClient;
import com.vic8b.githubproxy.exception.GitHubClientException;
import com.vic8b.githubproxy.exception.client.GitHubUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;

@Component
@Slf4j
public class GitHubClientFallbackFactory implements FallbackFactory<GitHubClient> {
    @Override
    public GitHubClient create(Throwable cause) {
        log.error("An exception occurred when calling the GitHubClient", cause);
        Throwable actualCause = cause instanceof ExecutionException && cause.getCause() != null ? cause.getCause() : cause;
        return (owner, repositoryName) -> {
            log.info("[Fallback] getRepositoryData");
            if (actualCause instanceof GitHubClientException exception) {
                throw exception;
            }
            throw new GitHubUnavailableException("Unexpected error occurred while communicating with GitHub API",
                    actualCause);
        };
    }
}
