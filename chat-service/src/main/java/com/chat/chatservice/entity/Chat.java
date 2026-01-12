package com.chat.chatservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "chats")
public class Chat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String chatId;

    @ElementCollection
    @CollectionTable(
            name = "chat_participants",
            joinColumns = @JoinColumn(name = "chat_id")
    )
    @Column(name = "participant_username")
    private Set<String> participants;

    private LocalDateTime createdAt;

    public Chat() {}

    public Long getId() { return id; }
    public String getChatId() { return chatId; }
    public Set<String> getParticipants() { return participants; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static ChatBuilder builder() { return new ChatBuilder(); }

    public static class ChatBuilder {
        private Chat chat = new Chat();

        public ChatBuilder chatId(String chatId) {
            chat.chatId = chatId;
            return this;
        }

        public ChatBuilder participants(Set<String> participants) {
            chat.participants = participants;
            return this;
        }

        public ChatBuilder createdAt(LocalDateTime createdAt) {
            chat.createdAt = createdAt;
            return this;
        }

        public Chat build() {
            return chat;
        }
    }
}