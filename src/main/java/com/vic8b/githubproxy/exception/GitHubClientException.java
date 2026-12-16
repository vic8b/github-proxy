package com.vic8b.githubproxy.exception;

import org.springframework.http.HttpStatus;

public class GitHubClientException extends GitHubProxyException {
    public GitHubClientException(String message, HttpStatus status) {
        super(message, status);
    }

    public GitHubClientException(String message, HttpStatus status, Throwable cause) {
        super(message, status, cause);
    }
}
