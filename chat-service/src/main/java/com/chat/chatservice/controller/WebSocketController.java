package com.chat.chatservice.controller;

import com.chat.chatservice.service.ChatService;
import com.chat.common.dto.MessageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Controller
public class WebSocketController {

    private static final Logger log = LoggerFactory.getLogger(WebSocketController.class);
    private final ChatService chatService;

    public WebSocketController(ChatService chatService) {
        this.chatService = chatService;
    }

    @MessageMapping("/private-message")
    public void sendPrivateMessage(@Payload MessageDto message, Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    UNAUTHORIZED,
                    "WebSocket connection is not authenticated"
            );
        }

        String sender = principal.getName();

        if (message == null ||
                message.getRecipient() == null ||
                message.getRecipient().isBlank() ||
                message.getContent() == null ||
                message.getContent().isBlank()) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Invalid message payload"
            );
        }

        if (sender.equals(message.getRecipient())) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Cannot send message to yourself"
            );
        }

        log.info("Received private message from: {} to: {}", sender, message.getRecipient());

        chatService.processPrivateMessage(message, sender);
    }
}