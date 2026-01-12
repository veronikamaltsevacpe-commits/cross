package com.chat.chatservice.service;

import com.chat.chatservice.entity.Chat;
import com.chat.chatservice.entity.Message;
import com.chat.chatservice.repository.ChatRepository;
import com.chat.chatservice.repository.ChatUserRepository;
import com.chat.chatservice.repository.MessageRepository;
import com.chat.chatservice.thread.ChatWorkerManager;
import com.chat.common.dto.MessageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class ChatService {
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final ChatUserRepository chatUserRepository;
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final ChatWorkerManager chatWorkerManager;
    private final SimpMessagingTemplate messagingTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final MessagePersistenceService messagePersistenceService;

    public ChatService(ChatUserRepository chatUserRepository,
                       ChatRepository chatRepository,
                       MessageRepository messageRepository,
                       ChatWorkerManager chatWorkerManager,
                       SimpMessagingTemplate messagingTemplate,
                       RabbitTemplate rabbitTemplate,
                       MessagePersistenceService messagePersistenceService) {
        this.chatUserRepository = chatUserRepository;
        this.chatRepository = chatRepository;
        this.messageRepository = messageRepository;
        this.chatWorkerManager = chatWorkerManager;
        this.messagingTemplate = messagingTemplate;
        this.rabbitTemplate = rabbitTemplate;
        this.messagePersistenceService = messagePersistenceService;
    }

    public void processPrivateMessage(MessageDto messageDto, String sender) {
        if (!chatUserRepository.existsByUsername(messageDto.getRecipient())) {
            log.error("Recipient {} not found", messageDto.getRecipient());
            return;
        }

        String chatId = generateChatId(sender, messageDto.getRecipient());

        chatWorkerManager.submit(chatId, () -> {
            try {
                Message savedMessage = messagePersistenceService.saveMessage(chatId, sender, messageDto);
                MessageDto responseDto = convertToDto(savedMessage);

                rabbitTemplate.convertAndSend("chat.exchange", "message.private", responseDto);

                messagingTemplate.convertAndSendToUser(
                        messageDto.getRecipient(),
                        "/queue/messages",
                        responseDto
                );

                log.info("Message from {} delivered to {}", sender, messageDto.getRecipient());
            } catch (Exception e) {
                log.error("Error processing message: {}", e.getMessage());
            }
        });
    }

    public List<Chat> getUserChats(String username) {
        return chatRepository.findByParticipant(username);
    }

    public boolean isUserParticipant(String chatId, String username) {
        return chatRepository.findByChatId(chatId)
                .map(chat -> chat.getParticipants().contains(username))
                .orElse(false);
    }

    public Page<MessageDto> getChatMessages(String chatId, int page, int size) {
        return messageRepository.findByChatChatIdOrderByCreatedAtDesc(chatId, PageRequest.of(page, size))
                .map(this::convertToDto);
    }

    private String generateChatId(String user1, String user2) {
        String[] users = {user1, user2};
        Arrays.sort(users);
        return users[0] + "_" + users[1];
    }

    private MessageDto convertToDto(Message message) {
        return MessageDto.builder()
                .id(message.getId())
                .chatId(message.getChat().getChatId())
                .sender(message.getSender())
                .recipient(message.getRecipient())
                .content(message.getContent())
                .type(message.getType())
                .createdAt(message.getCreatedAt())
                .read(message.isRead())
                .build();
    }
}