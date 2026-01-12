package com.chat.chatservice.controller;

import com.chat.chatservice.entity.Chat;
import com.chat.chatservice.service.ChatService;
import com.chat.common.dto.ChatDto;
import com.chat.common.dto.MessageDto;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chats")
public class ChatRestController {
    private final ChatService chatService;

    public ChatRestController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public ResponseEntity<List<ChatDto>> getUserChats(Principal principal) {
        List<Chat> chats = chatService.getUserChats(principal.getName());
        List<ChatDto> dtos = chats.stream()
                .map(c -> new ChatDto(c.getChatId(), c.getParticipants()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{chatId}/messages")
    public ResponseEntity<Page<MessageDto>> getMessages(@PathVariable String chatId, Principal principal) {
        if (!chatService.isUserParticipant(chatId, principal.getName())) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(chatService.getChatMessages(chatId, 0, 50));
    }
}