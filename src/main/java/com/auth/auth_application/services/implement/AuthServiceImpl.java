package com.auth.auth_application.services.implement;

import com.auth.auth_application.dtos.StudentDto;
import com.auth.auth_application.services.AuthService;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final StudentServiceImpl studentService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public StudentDto registerStudent(StudentDto studentDto) {
        studentDto.setPassword(passwordEncoder.encode(studentDto.getPassword()));    // Encoded password
        return studentService.createStudent(studentDto);
    }
}
