package com.chat.common.dto;

import java.time.LocalDateTime;

public class MessageDto {
    private Long id;
    private String chatId;
    private String sender;
    private String recipient;
    private String content;
    private MessageType type;
    private LocalDateTime createdAt;
    private boolean read;

    public MessageDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public MessageType getType() { return type; }
    public void setType(MessageType type) { this.type = type; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public static MessageDtoBuilder builder() { return new MessageDtoBuilder(); }

    public static class MessageDtoBuilder {
        private MessageDto dto = new MessageDto();
        public MessageDtoBuilder id(Long id) { dto.setId(id); return this; }
        public MessageDtoBuilder chatId(String chatId) { dto.setChatId(chatId); return this; }
        public MessageDtoBuilder sender(String sender) { dto.setSender(sender); return this; }
        public MessageDtoBuilder recipient(String recipient) { dto.setRecipient(recipient); return this; }
        public MessageDtoBuilder content(String content) { dto.setContent(content); return this; }
        public MessageDtoBuilder type(MessageType type) { dto.setType(type); return this; }
        public MessageDtoBuilder createdAt(LocalDateTime createdAt) { dto.setCreatedAt(createdAt); return this; }
        public MessageDtoBuilder read(boolean read) { dto.setRead(read); return this; }
        public MessageDto build() { return dto; }
    }
}