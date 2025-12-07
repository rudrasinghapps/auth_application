package com.auth.auth_application.dtos;

public record LoginRequest(
        String email,
        String password
) {
}
