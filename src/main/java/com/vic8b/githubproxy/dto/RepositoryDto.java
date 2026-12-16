package com.vic8b.githubproxy.dto;

import java.time.Instant;

public record RepositoryDto(String fullName, String description, String cloneUrl, Long stars,
                            Instant createdAt) {
}
