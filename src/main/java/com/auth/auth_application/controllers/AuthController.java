package com.auth.auth_application.controllers;

import com.auth.auth_application.dtos.LoginRequest;
import com.auth.auth_application.dtos.StudentDto;
import com.auth.auth_application.dtos.TokenResponse;
import com.auth.auth_application.entities.RefreshToken;
import com.auth.auth_application.entities.Student;
import com.auth.auth_application.exceptions.ResourceNotFoundException;
import com.auth.auth_application.repositories.RefreshTokenRepo;
import com.auth.auth_application.repositories.StudentRepo;
import com.auth.auth_application.security.CookieService;
import com.auth.auth_application.security.JwtHelpher;
import com.auth.auth_application.security.JwtProperties;
import com.auth.auth_application.services.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.PublicKey;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final StudentRepo studentRepo;
    private final JwtHelpher jwtHelpher;
    private final ModelMapper modelMapper;
    private final JwtProperties jwtProperties;
    private final RefreshTokenRepo refreshTokenRepo;
    private final CookieService cookieService;


    @PostMapping("/register")
    public ResponseEntity<StudentDto> registerStudenbt(@RequestBody StudentDto studentDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerStudent(studentDto));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        Authentication authentication = authenticateLogin(loginRequest);
        Student student = studentRepo.findByEmail(loginRequest.email())
                .orElseThrow(() -> new BadCredentialsException("Email not found in Db  ********"));
        if (!student.isEnable()) {
            throw new DisabledException("Student is disable");
        }

        String jti = UUID.randomUUID().toString();
        RefreshToken refreshTokenDbObject = RefreshToken.builder()
                .jti(jti)
                .student(student)
                .createdAt(Instant.now())
                .expiredAt(Instant.now().plusSeconds(jwtProperties.getRefreshTtlSeconds()))
                .revoked(false)
                .build();

        // Saving Information of refreshToken   -> Saving refresh Token Id
        refreshTokenRepo.save(refreshTokenDbObject);

        String refreshToken = jwtHelpher.generateRefreshToken(student, jti);
        String accessToken = jwtHelpher.generateAccessToken(student);

        // Attached Refresh Token in Coockies
        cookieService.addRefreshToken(response, refreshToken);


        TokenResponse tokenResponse = TokenResponse.of(
                accessToken,
                refreshToken,
                jwtHelpher.getProps().getAccessTtlSeconds(),
                modelMapper.map(student, StudentDto.class));
        return ResponseEntity.ok(tokenResponse);
    }


    private Authentication authenticateLogin(LoginRequest loginRequest) {
        try {
            return authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.email()
                    , loginRequest.password()));
        } catch (Exception e) {
            throw new BadCredentialsException("Invalid Email or Password");
        }
    }

    // Renew -> Access Token and RefreshToken....
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshToken(HttpServletRequest request, HttpServletResponse response) {

        String refreshToken = extractRefreshToken(request, jwtProperties)
                .orElseThrow(() -> new BadCredentialsException("Token not found"));

        if (!jwtHelpher.isRefreshToken(refreshToken)) {
            throw new BadCredentialsException("Invalid Refresh Token Type");
        }
        String extractJti = jwtHelpher.extractJti(refreshToken);

        RefreshToken extractInDbRefresh = refreshTokenRepo.findByJti(extractJti)
                .orElseThrow(() -> new RuntimeException(" RefreshToke Not Found In DB"));

        if(extractInDbRefresh.isRevoked()){
            throw  new BadCredentialsException("Refresh Token Revoked");
        }

        if(extractInDbRefresh.getExpiredAt().isBefore(Instant.now())){
            throw new BadCredentialsException("Refresh Token Expired");
        }

        if(!extractInDbRefresh.getJti().equals(extractJti)){
            throw new BadCredentialsException("Jti Not Matched");
        }

        // Rotaing Refresh Token

        extractInDbRefresh.setRevoked(true);
        String newJti = UUID.randomUUID().toString();
        extractInDbRefresh.setReplacedBy(newJti);

        // Update Old Refresh Token In Db
        refreshTokenRepo.save(extractInDbRefresh);

        String studentEmail = jwtHelpher.extractEmail(refreshToken);
        Student fetchInDbStudent = studentRepo.findByEmail(studentEmail)
                .orElseThrow( ()-> new ResourceNotFoundException("For Refresh Token student Not Fetch") );

        String  newAccessToken = jwtHelpher.generateAccessToken(fetchInDbStudent);
        String  newRefreshToken = jwtHelpher.generateRefreshToken(fetchInDbStudent , newJti);

        // Generating New  Refresh Token
        RefreshToken newRefreshTokenDbObject = RefreshToken.builder()
                .jti(newJti)
                .student(fetchInDbStudent)
                .createdAt(Instant.now())
                .expiredAt(Instant.now().plusSeconds(jwtProperties.getRefreshTtlSeconds()))
                .revoked(false)
                .build();
        // Saving new Refresh Token  in DB
        refreshTokenRepo.save(newRefreshTokenDbObject);

        // ADD Coockies
        cookieService.addRefreshToken(response , newRefreshToken);

        // Generate Response Token
        TokenResponse tokenResponse = TokenResponse.of(
                newAccessToken,
                newRefreshToken,
                jwtHelpher.getProps().getAccessTtlSeconds(),
                modelMapper.map(fetchInDbStudent, StudentDto.class));
        return ResponseEntity.ok(tokenResponse);






    }


    // Extract Refresh Token
    public Optional<String> extractRefreshToken(HttpServletRequest request, JwtProperties properties) {

        // Reading Cookie for Cookies..
        Cookie cookies[] = request.getCookies();
        for (Cookie coocke : cookies) {
            if (coocke.getName().equals(properties.getRefreshTokenCookieName())) {
                return Optional.ofNullable(coocke.getValue());
            }
        }

        // Read Cookie from Body    ->    Not Recon=mended

        // Read Cookie from Headers ->    Not Recon=mended

        throw new BadCredentialsException("Cookies Not Found");
    }

    //LogOut
    @PostMapping("/logout")
    public ResponseEntity<Void> logOut(HttpServletRequest request , HttpServletResponse response){
        extractRefreshToken(request , jwtProperties).ifPresent( token ->{
            try {
                if(jwtHelpher.isRefreshToken(token)){
                    String jti = jwtHelpher.extractJti(token);
                    refreshTokenRepo.findByJti(jti).ifPresent(rt ->{
                        rt.setRevoked(true);
                        refreshTokenRepo.save(rt);
                    });
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        cookieService.clearRefreshCookie(response);
        SecurityContextHolder.clearContext();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


}
