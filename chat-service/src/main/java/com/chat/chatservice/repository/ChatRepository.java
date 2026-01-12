package com.chat.chatservice.repository;

import com.chat.chatservice.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    Optional<Chat> findByChatId(String chatId);
    List<Chat> findByParticipantsContaining(String username);
}