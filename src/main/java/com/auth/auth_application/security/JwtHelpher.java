package com.auth.auth_application.security;


import com.auth.auth_application.entities.Role;
import com.auth.auth_application.entities.Student;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;

@Component
@RequiredArgsConstructor
@Getter
public class JwtHelpher {

    private final SecretKey key;
    private final JwtProperties props;

    public String generateAccessToken(Student student) {



        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "ACCESS");
        List<String> roleName = student.getRoles()
                .stream()
                .map(Role::getRoleName)
                .toList();
        claims.put("roles", roleName);
        return Jwts.builder()
                .setClaims(claims)                               // should be first line   otherwise facing error
                .setSubject(student.getEmail())
                .setIssuer(props.getIssuer())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + props.getAccessTtlSeconds() * 1000 ))    // Converting MilliSecond to Second
                .signWith(key)
                .compact();
    }


    public String generateRefreshToken(Student student ,String jti) {

        return Jwts.builder()
                .setId(jti)
                .setSubject(student.getEmail())
                .setIssuer(props.getIssuer())
                .claim("type", "REFRESH")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + props.getRefreshTtlSeconds() * 1000  ))  // Converting MilliSecond to Second
                .signWith(key)
                .compact();
    }

    public Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractEmail(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String extractJti(String token) {
        Claims claims = getClaims(token);
        return claims.getId(); // Return  jti
    }


    public boolean isAccessToken(String token) {
        Claims claims = getClaims(token);
        String type = claims.get("type", String.class);
        return "ACCESS".equals(type);
    }


    public boolean isRefreshToken(String token) {
        Claims claims = getClaims(token);
        String type = claims.get("type", String.class);
        return "REFRESH".equals(type);
    }


    public boolean validateToken(String token, Student student) {
        Claims claims = getClaims(token);
        String subject = claims.getSubject();
        Date expiration = claims.getExpiration();
        return subject != null
                && subject.equals(student.getEmail())
                && expiration.after(new Date());
    }


}
