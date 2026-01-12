package com.chat.common.dto;

public class AuthResponse {
    private String token;
    private String username;
    private String email;

    public AuthResponse() {}
    public AuthResponse(String token, String username, String email) {
        this.token = token;
        this.username = username;
        this.email = email;
    }

    public static AuthResponseBuilder builder() { return new AuthResponseBuilder(); }

    public String getToken() { return token; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }

    public static class AuthResponseBuilder {
        private String token;
        private String username;
        private String email;
        public AuthResponseBuilder token(String token) { this.token = token; return this; }
        public AuthResponseBuilder username(String username) { this.username = username; return this; }
        public AuthResponseBuilder email(String email) { this.email = email; return this; }
        public AuthResponse build() { return new AuthResponse(token, username, email); }
    }
}