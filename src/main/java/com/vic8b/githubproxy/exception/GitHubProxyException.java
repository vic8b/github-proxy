package com.vic8b.githubproxy.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class GitHubProxyException extends RuntimeException {
    private final HttpStatus status;

    public GitHubProxyException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public GitHubProxyException(String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
