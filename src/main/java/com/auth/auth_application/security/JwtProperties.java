package com.auth.auth_application.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "security.jwt")
@Data
public class JwtProperties {

    private String secret;
    private String issuer;

    private long accessTtlSeconds;
    private long refreshTtlSeconds;

    private String refreshTokenCookieName;
    private boolean cookieSecure;
    private boolean cookieHttpOnly;
    private String cookieSameSite;
    private  String cookieDomain;
}
