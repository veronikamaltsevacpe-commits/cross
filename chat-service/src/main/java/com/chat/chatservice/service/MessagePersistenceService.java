package com.chat.chatservice.service;

import com.chat.chatservice.entity.Chat;
import com.chat.chatservice.entity.Message;
import com.chat.chatservice.repository.ChatRepository;
import com.chat.chatservice.repository.MessageRepository;
import com.chat.common.dto.MessageDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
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
                    Chat newChat = Chat.builder()
                            .chatId(chatId)
                            .participants(Set.of(sender, messageDto.getRecipient()))
                            .createdAt(LocalDateTime.now())
                            .build();
                    return chatRepository.save(newChat);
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