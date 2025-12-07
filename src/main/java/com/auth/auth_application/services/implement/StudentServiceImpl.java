package com.auth.auth_application.services.implement;

import com.auth.auth_application.dtos.StudentDto;
import com.auth.auth_application.entities.Student;
import com.auth.auth_application.exceptions.ResourceNotFoundException;
import com.auth.auth_application.helpher.StudentHelpher;
import com.auth.auth_application.repositories.StudentRepo;
import com.auth.auth_application.services.StudentService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepo studentRepo;
    private final ModelMapper modelMapper;

    @Override
    public StudentDto createStudent(StudentDto studentDto) {
        if (studentDto.getEmail() == null || studentDto.getEmail().isBlank())
            throw new IllegalArgumentException("Email Not found or Email is empty");

        Student student = modelMapper.map(studentDto, Student.class);
        Student savedStudent = studentRepo.save(student);
        return modelMapper.map(savedStudent, StudentDto.class);
    }

    @Override
    public StudentDto getStudentByEmailId(String email) {
        Student student = studentRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student Not in Databases"));
        return modelMapper.map(student, StudentDto.class);
    }

    @Override
    public StudentDto updateStudent(StudentDto studentDto, String studentId) {
        UUID studentParseId = StudentHelpher.parseUUID(studentId);
        Student studentExesting =  studentRepo.findById(studentParseId)
                .orElseThrow( ()-> new ResourceNotFoundException("Student Not Found"));
        // TODO: change the password updation login
        if(studentDto.getPassword() != null ) studentExesting.setPassword(studentDto.getPassword());
        if(studentDto.getProvider() != null) studentExesting.setProvider(studentDto.getProvider());
        studentExesting.setEnable(studentDto.isEnable());

        Student updateStudent =  studentRepo.save(studentExesting);
        return modelMapper.map(updateStudent , StudentDto.class);
    }

    @Override
    public void deleteStudent(String studetId) {
      UUID studentId = StudentHelpher.parseUUID(studetId);
      Student student =  studentRepo.findById(studentId)
              .orElseThrow( ()-> new ResourceNotFoundException("Student Not Found"));
      studentRepo.delete(student);

    }

    @Override
    public StudentDto getStudetById(String studentId) {
        UUID studentParseId = StudentHelpher.parseUUID(studentId);
        Student student =  studentRepo.findById(studentParseId)
                .orElseThrow( ()-> new ResourceNotFoundException("Student Not Found"));
        return  modelMapper.map(student ,StudentDto.class);

    }

    @Override
    public Iterable<StudentDto> getAllStudent() {
        return studentRepo
                .findAll()
                .stream()
                .map(student -> modelMapper.map(student, StudentDto.class))
                .toList();
    }
}
