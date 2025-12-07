package com.auth.auth_application.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

import java.util.UUID;
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@Entity
public class Role {
    @Id
    private UUID id  = UUID.randomUUID();
    @Column(unique = true,nullable = false)
    private String roleName;
}
