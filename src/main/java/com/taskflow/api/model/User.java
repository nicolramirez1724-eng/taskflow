package com.taskflow.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    public static final String DEFAULT_ROLE = "USER";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 20)
    private String role = DEFAULT_ROLE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public User(String name, String email, String username, String password) {
        this(name, email, username, password, DEFAULT_ROLE);
    }

    public User(String name, String email, String username, String password, String role) {
        this.name = name;
        this.email = email;
        this.username = username;
        this.password = password;
        this.role = normalizeRole(role);
    }

    public static String normalizeRole(String value) {
        if (value == null || value.isBlank()) {
            return DEFAULT_ROLE;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "ADMIN", "USER", "DEV" -> normalized;
            default -> throw new IllegalArgumentException(
                    "Rol inválido: '" + value + "'. Los roles permitidos son: ADMIN, USER o DEV."
            );
        };
    }

    @PrePersist
    protected void onCreate() {
        this.role = normalizeRole(this.role);
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
