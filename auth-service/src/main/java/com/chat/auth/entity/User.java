package com.chat.auth.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue
    private UUID id;
    private String username;
    private String passwordHash;
    private String email;
    private LocalDateTime createdAt;

    public User() {}

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getEmail() { return email; }

    public static UserBuilder builder() { return new UserBuilder(); }

    public static class UserBuilder {
        private String username;
        private String passwordHash;
        private String email;
        public UserBuilder username(String username) { this.username = username; return this; }
        public UserBuilder passwordHash(String passwordHash) { this.passwordHash = passwordHash; return this; }
        public UserBuilder email(String email) { this.email = email; return this; }
        public User build() {
            User user = new User();
            user.username = this.username;
            user.passwordHash = this.passwordHash;
            user.email = this.email;
            return user;
        }
    }
}