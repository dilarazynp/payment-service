package com.venhancer.payment_service.config;



import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder.build();
    }

    @Bean("nomuPayWebClient")
    public WebClient nomuPayWebClient(
            WebClient.Builder builder,
            NomuPayConfig nomuPayConfig
    ) {

        return builder
                .baseUrl(nomuPayConfig.getApiUrl())
                .defaultHeaders(h -> h.setAccept(List.of(MediaType.TEXT_XML, MediaType.APPLICATION_XML)))
                .build();
    }
}