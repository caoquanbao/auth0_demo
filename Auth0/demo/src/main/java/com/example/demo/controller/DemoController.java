package com.example.demo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class DemoController {

    private static final Logger log = LoggerFactory.getLogger(DemoController.class);

    // Public endpoint
    @GetMapping("/")
    public Map<String, Object> hello() {
        return Map.of(
                "message", "public endpoint - không cần login"
        );
    }

    // Protected endpoint - phải login Auth0 mới vào được
    @GetMapping("/api/me")
    public Map<String, Object> me(
            @AuthenticationPrincipal OidcUser user,
            @RegisteredOAuth2AuthorizedClient("auth0") OAuth2AuthorizedClient authorizedClient
    ) {
        // ====== LOG TOKEN RA CONSOLE ======
        String accessToken = authorizedClient.getAccessToken().getTokenValue();
        String idToken = user.getIdToken().getTokenValue();

        log.info("===== AUTH0 TOKENS =====");
        log.info("Access Token  : {}", accessToken);
        log.info("ID Token      : {}", idToken);
        log.info("Access Token Expires At: {}", authorizedClient.getAccessToken().getExpiresAt());
        log.info("Principal (subject): {}", user.getSubject());
        log.info("=========================");

        // ====== TRẢ VỀ INFO USER NHƯ CŨ ======
        return Map.of(
                "name", user.getFullName(),
                "email", user.getEmail(),
                "issuer", user.getIssuer(),
                "subject", user.getSubject(),
                "claims", user.getClaims()
        );
    }
}
