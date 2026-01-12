package com.chat.chatservice.repository;

import com.chat.chatservice.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {
    Page<Message> findByChatChatIdOrderByCreatedAtDesc(String chatId, Pageable pageable);
}
