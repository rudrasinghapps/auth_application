package com.auth.auth_application.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Entity
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String email;
    private String password;
    private String image;
    private boolean enable = true;
    private Instant creatAt = Instant.now();
    private Instant updateAt = Instant.now();

    @Enumerated(EnumType.STRING)
    private Provider provider = Provider.LOCAL;

    @ManyToMany(fetch = FetchType.EAGER)
    private Set<Role> roles = new HashSet<>();

    @PrePersist                                   ///   Run Before to save into databasess...
    public void onCreated(){
        Instant now = Instant.now();
        if(creatAt == null)  creatAt = now;
        updateAt = now;
    }
    @PreUpdate                 //It runs before the UPDATE query.
    public void onUpdate(){
        updateAt = Instant.now();
    }


}
