package com.auth.auth_application.security;

import com.auth.auth_application.entities.Student;
import com.auth.auth_application.exceptions.ResourceNotFoundException;
import com.auth.auth_application.repositories.StudentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final StudentRepo studentRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Student student = studentRepo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Student Not found"));
        UserDetails user = User
                .withUsername(student.getEmail())
                .password(student.getPassword())
                .build();

        return user;
    }
}
