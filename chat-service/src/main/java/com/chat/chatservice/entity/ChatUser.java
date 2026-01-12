package com.chat.chatservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chat_users")
public class ChatUser {
    @Id
    private String username;

    public ChatUser() {}
    public ChatUser(String username) { this.username = username; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}