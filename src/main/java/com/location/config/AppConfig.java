package com.location.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AppConfig {

    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        int maxSizeInBytes = 10 * 1024 * 1024; // 10 MB

        return builder
                .codecs(configurer ->
                        configurer.defaultCodecs().maxInMemorySize(maxSizeInBytes))
                .build();
    }
}
