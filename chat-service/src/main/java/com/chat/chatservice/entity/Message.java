package com.chat.chatservice.entity;

import com.chat.common.dto.MessageType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id")
    private Chat chat;

    private String sender;
    private String recipient;
    private String content;

    @Enumerated(EnumType.STRING)
    private MessageType type;

    private LocalDateTime createdAt;
    private boolean isRead;

    public Message() {}

    public Long getId() { return id; }
    public Chat getChat() { return chat; }
    public String getSender() { return sender; }
    public String getRecipient() { return recipient; }
    public String getContent() { return content; }
    public MessageType getType() { return type; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isRead() { return isRead; }

    public static MessageBuilder builder() { return new MessageBuilder(); }

    public static class MessageBuilder {
        private Message message = new Message();
        public MessageBuilder chat(Chat chat) { message.chat = chat; return this; }
        public MessageBuilder sender(String sender) { message.sender = sender; return this; }
        public MessageBuilder recipient(String recipient) { message.recipient = recipient; return this; }
        public MessageBuilder content(String content) { message.content = content; return this; }
        public MessageBuilder type(MessageType type) { message.type = type; return this; }
        public MessageBuilder createdAt(LocalDateTime createdAt) { message.createdAt = createdAt; return this; }
        public MessageBuilder isRead(boolean isRead) { message.isRead = isRead; return this; }
        public Message build() { return message; }
    }
}