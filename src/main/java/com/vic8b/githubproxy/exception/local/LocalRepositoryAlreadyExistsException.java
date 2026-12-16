package com.vic8b.githubproxy.exception.local;

import com.vic8b.githubproxy.exception.GitHubProxyException;
import org.springframework.http.HttpStatus;

public class LocalRepositoryAlreadyExistsException extends GitHubProxyException {
    public LocalRepositoryAlreadyExistsException(String owner, String repositoryName) {
        super("Repository " + repositoryName + " by " + owner + " already exists", HttpStatus.CONFLICT);
    }
}
