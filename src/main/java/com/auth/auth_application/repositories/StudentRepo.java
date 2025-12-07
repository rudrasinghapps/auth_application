package com.auth.auth_application.repositories;

import com.auth.auth_application.entities.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StudentRepo extends JpaRepository<Student , UUID> {

    Optional<Student> findByEmail(String email);              // Custom Finder Method..
}
