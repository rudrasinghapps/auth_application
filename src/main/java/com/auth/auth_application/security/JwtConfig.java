package com.auth.auth_application.security;

import io.jsonwebtoken.security.Keys;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;

@Configuration
public class JwtConfig {
    @Bean
    public SecretKey secretKey(JwtProperties props) {
        return Keys.hmacShaKeyFor(props.getSecret().getBytes());
    }
}
