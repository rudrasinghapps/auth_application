package com.auth.auth_application.controllers;

import com.auth.auth_application.dtos.StudentDto;
import com.auth.auth_application.services.implement.StudentServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/student")
@AllArgsConstructor
public class StudentController {

    private final StudentServiceImpl studentService;


    // Create Student
    @PostMapping()
    public ResponseEntity<StudentDto> saveStudent(@RequestBody StudentDto studentDto){
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(studentDto));
    }

    // Get All Student
    @GetMapping()
    public ResponseEntity<Iterable<StudentDto>> getAllStudent(){
       return  ResponseEntity.ok(studentService.getAllStudent());
    }

    // Get Student By Email
    @GetMapping("/email/{email}")
    public ResponseEntity<StudentDto>  getStudentByEmail(@PathVariable String email){
        return  ResponseEntity.ok(studentService.getStudentByEmailId(email));
    }


    // Delete Student
    @DeleteMapping("/{studentId}")
    public ResponseEntity<String> deleteStudentById(@PathVariable String studentId) {
        studentService.deleteStudent(studentId);
        return ResponseEntity.ok("Student deleted successfully");
    }

    // Update Student
    @PutMapping("/{studentId}")
    public ResponseEntity<StudentDto> updateStudent(@RequestBody StudentDto studentDto, @PathVariable String studentId  ){
        return ResponseEntity.ok(studentService.updateStudent(studentDto ,studentId));
    }

    // Get Student By id
    @GetMapping("/studentId/{studentId}")
    public ResponseEntity<StudentDto> getStudentById(@PathVariable String studentId){
        return  ResponseEntity.ok(studentService.getStudetById(studentId));
    }







}
