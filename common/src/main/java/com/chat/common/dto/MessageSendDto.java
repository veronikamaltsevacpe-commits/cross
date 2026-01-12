package com.chat.common.dto;

public class MessageSendDto {
    private String recipient;
    private String content;
    private MessageType type;

    public MessageSendDto(String recipient, String content, MessageType type) {
        this.recipient = recipient;
        this.content = content;
        this.type = type;
    }

    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public MessageType getType() { return type; }
    public void setType(MessageType type) { this.type = type; }

    public static MessageSendDtoBuilder builder() { return new MessageSendDtoBuilder(); }

    public static class MessageSendDtoBuilder {
        private String recipient;
        private String content;
        private MessageType type;
        public MessageSendDtoBuilder recipient(String recipient) { this.recipient = recipient; return this; }
        public MessageSendDtoBuilder content(String content) { this.content = content; return this; }
        public MessageSendDtoBuilder type(MessageType type) { this.type = type; return this; }
        public MessageSendDto build() { return new MessageSendDto(recipient, content, type); }
    }
}