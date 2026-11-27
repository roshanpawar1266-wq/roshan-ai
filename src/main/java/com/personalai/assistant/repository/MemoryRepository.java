package com.personalai.assistant.repository;

import com.personalai.assistant.entity.Memory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemoryRepository extends JpaRepository<Memory, Long> {

    List<Memory> findByContentContainingIgnoreCase(String keyword);
    boolean existsByContentIgnoreCase(String content);

    List<Memory> findByUserId(Long userId);

    List<Memory> findByUserIdAndContentContainingIgnoreCase(
            Long userId, String keyword
    );

    Optional<Memory> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndContentIgnoreCase(Long userId, String content);
}
