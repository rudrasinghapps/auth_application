package com.auth.auth_application.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refreshToken" ,indexes = {
    @Index(name = "refresh_token_jti_index" , columnList = "jti")     // Creating Indexing for fast access
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "jti" , unique = true ,nullable = false ,updatable = false)
    private String jti;

    @ManyToOne(optional = false,fetch = FetchType.LAZY)
    private Student student;
    private Instant createdAt ;
    private Instant expiredAt ;
    private  boolean revoked;
    private  String replacedBy;

}
