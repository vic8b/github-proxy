package com.vic8b.githubproxy.exception.client;

import com.vic8b.githubproxy.exception.GitHubClientException;
import org.springframework.http.HttpStatus;

public class GitHubRepositoryNotFoundException extends GitHubClientException {
    public GitHubRepositoryNotFoundException(String url) {
        super("Repository not found: " + url, HttpStatus.NOT_FOUND);
    }
}
