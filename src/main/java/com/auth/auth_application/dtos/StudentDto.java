package com.auth.auth_application.dtos;


import com.auth.auth_application.entities.Provider;
import com.auth.auth_application.entities.Role;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDto {

    private UUID id;
    private String email;
    private String password;
    private String image;
    private boolean enable = true;
    private Instant creatAt = Instant.now();
    private Instant updateAt = Instant.now();
    private Provider provider = Provider.LOCAL;
    private Set<RoleDto> roles = new HashSet<>();

}
