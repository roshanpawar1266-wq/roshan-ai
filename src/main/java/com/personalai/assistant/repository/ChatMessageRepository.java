package com.personalai.assistant.repository;

import com.personalai.assistant.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findTop5ByConversationIdOrderByCreatedAtDesc(Long conversationId);


    List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(
            Long conversationId
    );
    void deleteByConversationId(Long conversationId);


    List<ChatMessage> findByConversationUserId(Long userId);

    Optional<ChatMessage> findByIdAndConversationUserId(Long id, Long userId);

    List<ChatMessage> findByConversationIdAndConversationUserIdOrderByCreatedAtAsc(
            Long conversationId, Long userId
    );

}
