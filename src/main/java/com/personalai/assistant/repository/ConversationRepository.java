package com.personalai.assistant.repository;

import com.personalai.assistant.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
public interface ConversationRepository extends JpaRepository<Conversation,Long> {

    List<Conversation> findByUserId(Long userId);
    Optional<Conversation> findByIdAndUserId(Long id, Long userId);


}
