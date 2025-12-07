package com.auth.auth_application.exceptions;

import com.auth.auth_application.dtos.ApiError;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.auth.auth_application.dtos.ErrorResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {




    @ExceptionHandler({
            UsernameNotFoundException.class,
            BadCredentialsException.class,
            DisabledException.class,
            CredentialsExpiredException.class,

    })
    public ResponseEntity<ApiError>  handleAuthException(Exception e , HttpServletRequest request){
        ApiError apiError = ApiError.of(HttpStatus.BAD_REQUEST.value(), "Bad Request --> ", e.getMessage(), request.getRequestURI());
        return  ResponseEntity.badRequest().body(apiError) ;
    }

    // Resource Not found Exception
     @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse>  handleResourceNotFoundException(ResourceNotFoundException exception){
      ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), HttpStatus.NOT_FOUND,"Resource Not found");
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    // IllegalArgument Exception
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse>  illegalArgumentException(IllegalArgumentException exception){
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), HttpStatus.BAD_REQUEST,"IllegalArgument");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }


}
