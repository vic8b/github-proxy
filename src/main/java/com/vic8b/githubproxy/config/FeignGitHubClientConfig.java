package com.vic8b.githubproxy.config;

import com.vic8b.githubproxy.decoder.GitHubErrorDecoder;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

public class FeignGitHubClientConfig {
    @Bean
    ErrorDecoder gitHubErrorDecoder() {
        return new GitHubErrorDecoder();
    }

    @Bean
    Retryer gitHubRetryer() {
        return new Retryer.Default(500L, TimeUnit.SECONDS.toMillis(3L), 3);
    }
}
