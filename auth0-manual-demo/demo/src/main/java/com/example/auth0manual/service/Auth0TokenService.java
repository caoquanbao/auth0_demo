package com.example.auth0manual.service;

import com.example.auth0manual.config.Auth0Properties;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class Auth0TokenService {

    private final Auth0Properties auth0Properties;
    private final RestTemplate restTemplate = new RestTemplate();

    public Auth0TokenService(Auth0Properties auth0Properties) {
        this.auth0Properties = auth0Properties;
    }

    public TokenResponse exchangeCodeForToken(String code) {
        String tokenUrl = "https://" + auth0Properties.getDomain() + "/oauth/token";

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "authorization_code");
        formData.add("client_id", auth0Properties.getClientId());
        formData.add("client_secret", auth0Properties.getClientSecret());
        formData.add("code", code);
        formData.add("redirect_uri", auth0Properties.getRedirectUri());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(formData, headers);

        log.info("Calling Auth0 /oauth/token at {}", tokenUrl);

        ResponseEntity<TokenResponse> response =
                restTemplate.postForEntity(tokenUrl, request, TokenResponse.class);

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            log.error("Failed to exchange code. Status: {}, Body: {}",
                    response.getStatusCode(), response.getBody());
            throw new RuntimeException("Failed to exchange code for token");
        }

        TokenResponse tokenResponse = response.getBody();
        log.info("Received token. token_type={}, expires_in={}",
                tokenResponse.getTokenType(), tokenResponse.getExpiresIn());

        return tokenResponse;
    }

@Data
public static class TokenResponse {
    private String access_token;
    private String id_token;
    private String token_type;
    private Long expires_in;
    private String scope;

    // Getter “đẹp” để dùng trong code
    public String getAccessToken() {
        return access_token;
    }

    public String getIdToken() {
        return id_token;
    }

    public String getTokenType() {
        return token_type;
    }

    public Long getExpiresIn() {
        return expires_in;
    }
}
}
