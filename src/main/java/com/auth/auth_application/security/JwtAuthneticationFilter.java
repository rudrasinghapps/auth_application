package com.auth.auth_application.security;

import com.auth.auth_application.dtos.ErrorResponse;
import com.auth.auth_application.entities.Student;
import com.auth.auth_application.exceptions.ResourceNotFoundException;
import com.auth.auth_application.repositories.StudentRepo;
import com.auth.auth_application.services.StudentService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthneticationFilter extends OncePerRequestFilter {

    private final JwtHelpher jwtHelpher;
    private final StudentRepo studentRepo;

    @Override
    protected void doFilterInternal(HttpServletRequest request
            , HttpServletResponse response
            , FilterChain filterChain) throws ServletException, IOException {

        String authheader = request.getHeader("Authorization");

        if (authheader == null || !authheader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authheader.substring(7);

        try {
            if (!jwtHelpher.isAccessToken(token)) {
                filterChain.doFilter(request, response);
                return;
            }

            String email = jwtHelpher.extractEmail(token);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                Student studentdetails = studentRepo.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException("Not found in Database"));
                if (jwtHelpher.validateToken(token, studentdetails)) {
                    List<? extends GrantedAuthority> roleList = studentdetails.getRoles()
                            .stream()
                            .map(role -> new SimpleGrantedAuthority(role.getRoleName()))
                            .toList();
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(studentdetails, null, roleList);
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }

            filterChain.doFilter(request, response);

        } catch (ExpiredJwtException ex){
            request.setAttribute("Jwt_exception" , ex);
            SecurityContextHolder.clearContext();
            new JwtAuthenticationEntryPoint()
                    .commence(request, response, new BadCredentialsException("Token expired"));
        }catch (JwtException ex){
            request.setAttribute("jwt_exception", ex);
            SecurityContextHolder.clearContext();
            new JwtAuthenticationEntryPoint()
                    .commence(request, response, new BadCredentialsException("Invalid Token"));

        }

    }


    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/v1/auth/")) return true;  // Skip auth endpoints
        if (uri.equals("/error")) return true;             // Skip error dispatch
        return false;
    }


}
