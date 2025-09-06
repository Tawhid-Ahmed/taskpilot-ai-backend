package com.tawhid.taskpilotai.auth.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Set;

@Entity
@Table(name="users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column( unique = true,nullable = false)
    private String username;

    @Column( unique = true,nullable = false)
    private String email;
    @Column( nullable = false)
    private String password;
    private Set<Role> roles;

    private Instant createdAt= Instant.now();
    private Instant updatedAt= Instant.now();
}
