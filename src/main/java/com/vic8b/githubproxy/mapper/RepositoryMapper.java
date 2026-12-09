package com.vic8b.githubproxy.mapper;

import com.vic8b.githubproxy.dto.GitHubResponseDto;
import com.vic8b.githubproxy.dto.RepositoryDataDto;
import com.vic8b.githubproxy.model.GitHubRepositoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RepositoryMapper {
    GitHubRepositoryEntity toEntity(GitHubResponseDto response, String owner, String repositoryName);
    @Mapping(target = "stars", source = "stargazersCount")
    RepositoryDataDto toDto(GitHubResponseDto response);
    @Mapping(target = "stars", source = "stargazersCount")
    RepositoryDataDto toDto(GitHubRepositoryEntity repository);
}
