
package com.personalai.assistant.repository;

import com.personalai.assistant.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query(value = "SELECT * FROM users WHERE id = :userId FOR UPDATE",
            nativeQuery = true)
    Optional<User> findByIdForUpdate(@Param("userId") Long userId);
}
