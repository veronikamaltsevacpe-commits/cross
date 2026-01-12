package com.chat.chatservice.repository;

import com.chat.chatservice.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ChatRepository extends JpaRepository<Chat, Long> {

    Optional<Chat> findByChatId(String chatId);

    @Query("select c from Chat c join c.participants p where p = :username")
    List<Chat> findByParticipant(String username);
}
