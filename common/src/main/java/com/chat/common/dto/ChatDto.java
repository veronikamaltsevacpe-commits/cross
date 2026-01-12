package com.chat.common.dto;

import java.util.Set;

public class ChatDto {
    private String chatId;
    private Set<String> participants;

    public ChatDto() {}
    public ChatDto(String chatId, Set<String> participants) {
        this.chatId = chatId;
        this.participants = participants;
    }

    public String getChatId() { return chatId; }
    public Set<String> getParticipants() { return participants; }

    public static ChatDtoBuilder builder() { return new ChatDtoBuilder(); }

    public static class ChatDtoBuilder {
        private String chatId;
        private Set<String> participants;
        public ChatDtoBuilder chatId(String chatId) { this.chatId = chatId; return this; }
        public ChatDtoBuilder participants(Set<String> participants) { this.participants = participants; return this; }
        public ChatDto build() { return new ChatDto(chatId, participants); }
    }
}