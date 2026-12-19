package com.ecobike.ecobike_backend;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    // Null for users who signed in with Google only
    private String passwordHash;

    @Column(nullable = false)
    private String name;

    // Google's unique user id (the "sub" value); null for email/password users
    @Column(unique = true)
    private String googleId;

    // Google profile picture URL; null for email/password users
    private String pictureUrl;

    private Instant createdAt = Instant.now();

    // When this user last signed in (any method); null until their next sign-in
    private Instant lastLoginAt;
}