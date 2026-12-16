package com.vic8b.githubproxy.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record GitHubResponseDto(@JsonProperty("full_name") String fullName, String description,
                         @JsonProperty("clone_url") String cloneUrl, @JsonProperty("stargazers_count") Long stargazersCount,
                         @JsonProperty("created_at") Instant createdAt) {
}
