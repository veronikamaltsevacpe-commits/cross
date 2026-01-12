package com.chat.chatservice.repository;

import com.chat.chatservice.entity.ChatUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatUserRepository extends JpaRepository<ChatUser, String> {
    boolean existsByUsername(String username);
}