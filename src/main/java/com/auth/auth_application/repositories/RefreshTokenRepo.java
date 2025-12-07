package com.auth.auth_application.repositories;

import com.auth.auth_application.entities.RefreshToken;
import com.auth.auth_application.entities.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepo extends JpaRepository<RefreshToken , UUID> {
    Optional<RefreshToken> findByJti(String jti);
}
