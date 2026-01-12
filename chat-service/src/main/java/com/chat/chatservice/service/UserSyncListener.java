package com.chat.chatservice.service;

import com.chat.chatservice.entity.ChatUser;
import com.chat.chatservice.repository.ChatUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class UserSyncListener {

    private static final Logger log = LoggerFactory.getLogger(UserSyncListener.class);
    private final ChatUserRepository userRepository;

    public UserSyncListener(ChatUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @RabbitListener(queues = "user.sync.queue")
    public void handleUserRegistration(String username) {
        log.info("Syncing user: {}", username);
        if (!userRepository.existsByUsername(username)) {
            userRepository.save(new ChatUser(username));
        }
    }
}