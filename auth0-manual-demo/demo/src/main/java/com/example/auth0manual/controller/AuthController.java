package com.example.auth0manual.controller;

import com.example.auth0manual.config.Auth0Properties;
import com.example.auth0manual.service.Auth0TokenService;
import com.example.auth0manual.service.Auth0TokenService.TokenResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final Auth0Properties auth0Properties;
    private final Auth0TokenService auth0TokenService;

    /**
     * B1: Redirect user sang trang login của Auth0 để lấy authorization code
     */
    @GetMapping("/login")
    public ResponseEntity<Void> login(HttpSession session) {

        // Tạo state random lưu vào session để bảo vệ CSRF
        String state = UUID.randomUUID().toString();
        session.setAttribute("oauth_state", state);

        // Đọc config từ application.yml
        String domain = auth0Properties.getDomain();
        String clientId = auth0Properties.getClientId();
        String redirectUri = urlEncode(auth0Properties.getRedirectUri());
        String scope = urlEncode(auth0Properties.getScope());

        // Tạo URL redirect đến Auth0
        String authorizeUrl = "https://" + domain + "/authorize"
                + "?response_type=code"
                + "&client_id=" + clientId
                + "&redirect_uri=" + redirectUri
                + "&scope=" + scope
                + "&state=" + state;

        return ResponseEntity.status(302)
                .header("Location", authorizeUrl)
                .build();
    }

    /**
     * B2: Auth0 redirect về với ?code=...&state=...
     * Hỗ trợ cả:
     * /callback
     * /login/oauth2/code/auth0
     */
    @GetMapping({ "/callback", "/login/oauth2/code/auth0" })
    public ResponseEntity<String> callback(
            @RequestParam("code") String code,
            @RequestParam(value = "state", required = false) String state,
            HttpSession session) {

        // Lấy state trong session
        String sessionState = (String) session.getAttribute("oauth_state");

        // Nếu không khớp thì cảnh báo (hoặc trả lỗi)
        if (sessionState == null || !sessionState.equals(state)) {
            return ResponseEntity.badRequest().body("Invalid state");
        }

        // Xóa state cho sạch session
        session.removeAttribute("oauth_state");

        // Tự gọi Auth0 /oauth/token để đổi code → token
        TokenResponse tokenResponse = auth0TokenService.exchangeCodeForToken(code);

        String accessToken = tokenResponse.getAccessToken();
        String idToken = tokenResponse.getIdToken();

        String body = "===== TOKEN RECEIVED =====\n\n"
                + "accessToken = " + accessToken + "\n\n"
                + "idToken = " + idToken + "\n\n"
                + "token_type = " + tokenResponse.getTokenType() + "\n"
                + "expires_in = " + tokenResponse.getExpiresIn() + "\n"
                + "scope = " + tokenResponse.getScope() + "\n";

        return ResponseEntity.ok(body);
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
