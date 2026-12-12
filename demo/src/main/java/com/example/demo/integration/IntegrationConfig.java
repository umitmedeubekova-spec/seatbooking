package com.example.demo.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class IntegrationConfig {

    /**
     * Timeouts are aligned with the performance budget from practice 2:
     * a slow external system must not hold our request threads.
     */
    @Bean
    RestClient universityClient(@Value("${integration.university.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1000);
        factory.setReadTimeout(2000);
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }
}
