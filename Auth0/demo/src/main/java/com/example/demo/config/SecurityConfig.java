package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable()) // REST API, nếu sau này xài cookie form submit thì cân nhắc bật lại
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/public/**", "/health").permitAll()
                .anyRequest().authenticated()
            )
            // Browser-based login qua Auth0 (authorization_code flow)
            .oauth2Login(Customizer.withDefaults())
            .logout(logout -> logout
                .logoutSuccessUrl("/").permitAll()
            );

        return http.build();
    }
}
