package com.auth.auth_application.dtos;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        long expireIn,
        String tokenType,
        StudentDto studentDto

) {

    public static TokenResponse of(String accessToken
            , String refreshToken
            , long expireIn
            , StudentDto studentDto) {

        return new TokenResponse(accessToken, refreshToken, expireIn, "Bearer", studentDto);

    }

}
