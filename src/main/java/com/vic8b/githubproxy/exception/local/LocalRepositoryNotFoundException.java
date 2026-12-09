package com.vic8b.githubproxy.exception.local;

import com.vic8b.githubproxy.exception.GitHubProxyException;
import org.springframework.http.HttpStatus;

public class LocalRepositoryNotFoundException extends GitHubProxyException {
    public LocalRepositoryNotFoundException(String owner, String repositoryName) {
        super("Repository " + repositoryName + " by " + owner + " not found", HttpStatus.NOT_FOUND);
    }
}
