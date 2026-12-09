package com.vic8b.githubproxy.exception.client;

import com.vic8b.githubproxy.exception.GitHubClientException;
import org.springframework.http.HttpStatus;

public class GitHubForbiddenException extends GitHubClientException {
    public GitHubForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
