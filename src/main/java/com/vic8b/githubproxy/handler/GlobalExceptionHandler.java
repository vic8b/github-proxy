package com.vic8b.githubproxy.handler;

import com.vic8b.githubproxy.dto.ErrorMessageDto;
import com.vic8b.githubproxy.exception.GitHubProxyException;
import feign.RetryableException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy'T'HH:mm:ss");

    @ExceptionHandler(Exception.class)
    public ErrorMessageDto handleUnexpectedException(Exception exception, HttpServletResponse response) {
        int exceptionStatusValue = HttpStatus.INTERNAL_SERVER_ERROR.value();
        response.setStatus(exceptionStatusValue);
        log.error("Unexpected error", exception);
        return ErrorMessageDto.of("Unknown error", exceptionStatusValue, getCurrentTimeStamp());
    }

    @ExceptionHandler(GitHubProxyException.class)
    public ErrorMessageDto handleGitHubProxyException(GitHubProxyException exception, HttpServletResponse response) {
        int exceptionStatusValue = exception.getStatus().value();
        response.setStatus(exceptionStatusValue);
        log.warn("GitHub Proxy exception handled: type={}, message={}", exception.getClass().getSimpleName(), exception.getMessage());
        return ErrorMessageDto.of(exception.getMessage(), exceptionStatusValue, getCurrentTimeStamp());
    }

    @ExceptionHandler(RetryableException.class)
    public ErrorMessageDto handleRetryableException(RetryableException exception, HttpServletResponse response) {
        HttpStatus status = exception.status() == HttpStatus.SERVICE_UNAVAILABLE.value()
                ? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.BAD_GATEWAY;
        int exceptionStatusValue = status.value();
        response.setStatus(exceptionStatusValue);
        log.error("GitHub API request failed. Status: {}", exception.status(), exception);
        return ErrorMessageDto.of("GitHub API is temporarily unavailable", exceptionStatusValue, getCurrentTimeStamp());
    }

    private String getCurrentTimeStamp() {
        return LocalDateTime.now().format(FORMAT);
    }
}
