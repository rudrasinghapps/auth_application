package com.auth.auth_application.services;

import com.auth.auth_application.dtos.StudentDto;

import java.util.UUID;

public interface StudentService {

    StudentDto createStudent(StudentDto studentDto);                        // Create User

    StudentDto getStudentByEmailId(String email);                           // Get Student By Email

    StudentDto updateStudent(StudentDto studentDto, String studentId);      // Update Student

    void  deleteStudent(String studetId);                                   // Delete By Id

    StudentDto getStudetById(String studentId);                             // Get Student By id

    Iterable<StudentDto> getAllStudent();                                   // Get All Student
}
