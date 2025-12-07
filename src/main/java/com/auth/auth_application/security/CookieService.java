package com.auth.auth_application.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CookieService {

     private final JwtProperties jwtProperties;


     public  void addRefreshToken(HttpServletResponse response , String refreshToken){
         String cookieName = jwtProperties.getRefreshTokenCookieName();
         ResponseCookie responseCookie = ResponseCookie.from(cookieName ,refreshToken)
                 .httpOnly(jwtProperties.isCookieHttpOnly())
                 .secure(jwtProperties.isCookieSecure())
                 .path("/")
                 .sameSite(jwtProperties.getCookieSameSite())
                 .maxAge(jwtProperties.getRefreshTtlSeconds())
                 .build();
         response.addHeader("Set-Cookie", responseCookie.toString());
     }



     public  void clearRefreshCookie(HttpServletResponse response ){
         String cookieName = jwtProperties.getRefreshTokenCookieName();
         ResponseCookie responseCookie = ResponseCookie.from(cookieName ,"")
                 .httpOnly(jwtProperties.isCookieHttpOnly())
                 .secure(jwtProperties.isCookieSecure())
                 .path("/")
                 .sameSite(jwtProperties.getCookieSameSite())
                 .maxAge(0)
                 .build();
         response.addHeader("Set-Cookie", responseCookie.toString());
     }


}
