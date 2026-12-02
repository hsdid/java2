package com.example.demo.inDatabase.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "users")
@NoArgsConstructor
@Getter
public class User {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)
    private String role;

    public User(
            UUID id,
            String email,
            String password,
            String role
    ) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public User(
            UUID id,
            String email,
            String password
    ) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.role = "USER";
    }
}
