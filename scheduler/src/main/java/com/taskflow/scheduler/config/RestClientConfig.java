package com.taskflow.scheduler.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Duration;


@Configuration
public class RestClientConfig {


    @Bean
    public RestClient restClient(@Value("${taskflow.jobs.base-url}") String baseUrl,
                                 @Value("${taskflow.jobs.connect-timeout}") Duration connectTimeout,
                                 @Value("${taskflow.jobs.read-timeout}") Duration readTimeout
    ) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }
}
