package com.vic8b.githubproxy.exception.client;

import com.vic8b.githubproxy.exception.GitHubClientException;
import org.springframework.http.HttpStatus;

public class GitHubUnavailableException extends GitHubClientException {
    public GitHubUnavailableException(String message, Throwable cause) {
        super(message, HttpStatus.SERVICE_UNAVAILABLE, cause);
    }
}
