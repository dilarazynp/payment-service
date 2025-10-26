package com.venhancer.payment_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "nomupay")
public class NomuPayConfig {

    private String apiUrl;
    private String userCode;
    private String pin;

    private String successUrl;
    private String errorUrl;
    private String language;
}