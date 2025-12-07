package com.auth.auth_application.services;

import com.auth.auth_application.dtos.StudentDto;

public interface AuthService {

    StudentDto registerStudent(StudentDto studentDto);
}
