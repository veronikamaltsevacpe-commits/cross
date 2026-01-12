package com.chat.common.dto;

import java.util.UUID;

public class UserDto {
    private UUID id;
    private String username;
    private String email;
    private UserStatus status;

    public UserDto(UUID id, String username, String email, UserStatus status) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.status = status;
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public UserStatus getStatus() { return status; }

    public static UserDtoBuilder builder() { return new UserDtoBuilder(); }

    public static class UserDtoBuilder {
        private UUID id;
        private String username;
        private String email;
        private UserStatus status;
        public UserDtoBuilder id(UUID id) { this.id = id; return this; }
        public UserDtoBuilder username(String username) { this.username = username; return this; }
        public UserDtoBuilder email(String email) { this.email = email; return this; }
        public UserDtoBuilder status(UserStatus status) { this.status = status; return this; }
        public UserDto build() { return new UserDto(id, username, email, status); }
    }
}