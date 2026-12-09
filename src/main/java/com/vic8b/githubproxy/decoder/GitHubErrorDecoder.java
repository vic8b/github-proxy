package com.vic8b.githubproxy.decoder;

import com.vic8b.githubproxy.exception.GitHubClientException;
import com.vic8b.githubproxy.exception.client.GitHubForbiddenException;
import com.vic8b.githubproxy.exception.client.GitHubRepositoryNotFoundException;
import feign.FeignException;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

@Slf4j
public class GitHubErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String methodKey, Response response) {
        FeignException exception = FeignException.errorStatus(methodKey, response);
        HttpStatus httpStatus = HttpStatus.valueOf(response.status());
        String responseBody = exception.contentUTF8();
        log.error("GitHub client error. Method: {}, Status: {}, Body: {}", methodKey, httpStatus, responseBody);
        return switch (httpStatus) {
            case FORBIDDEN -> new GitHubForbiddenException("GitHub API refused to fulfill the request");
            case NOT_FOUND -> new GitHubRepositoryNotFoundException(response.request().url());
            case SERVICE_UNAVAILABLE -> new RetryableException(response.status(), exception.getMessage(),
                    response.request().httpMethod(), exception, (Long) null, response.request());
            default -> new GitHubClientException("Unexpected error occurred while communicating with GitHub API",
                    HttpStatus.BAD_GATEWAY);
        };
    }
}
