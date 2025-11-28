package com.example.auth0manual.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "auth0")
public class Auth0Properties {

    private String domain;
    private String clientId;
    private String clientSecret;
    private String redirectUri;
    private String scope;
}
