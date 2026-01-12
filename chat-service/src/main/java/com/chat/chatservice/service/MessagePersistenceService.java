package com.chat.chatservice.service;

import com.chat.chatservice.entity.Chat;
import com.chat.chatservice.entity.Message;
import com.chat.chatservice.repository.ChatRepository;
import com.chat.chatservice.repository.MessageRepository;
import com.chat.common.dto.MessageDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
public class MessagePersistenceService {
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;

    public MessagePersistenceService(ChatRepository chatRepository, MessageRepository messageRepository) {
        this.chatRepository = chatRepository;
        this.messageRepository = messageRepository;
    }

    @Transactional
    public Message saveMessage(String chatId, String sender, MessageDto messageDto) {
        Chat chat = chatRepository.findByChatId(chatId)
                .orElseGet(() -> {
                    Set<String> users = new HashSet<>();
                    users.add(sender);
                    users.add(messageDto.getRecipient());
                    return chatRepository.save(Chat.builder()
                            .chatId(chatId)
                            .participants(users)
                            .createdAt(LocalDateTime.now())
                            .build());
                });

        Message message = Message.builder()
                .chat(chat)
                .sender(sender)
                .recipient(messageDto.getRecipient())
                .content(messageDto.getContent())
                .type(messageDto.getType())
                .createdAt(LocalDateTime.now())
                .isRead(false)
                .build();

        return messageRepository.save(message);
    }
}