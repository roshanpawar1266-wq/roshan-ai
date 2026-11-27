
package com.personalai.assistant.repository;

import com.personalai.assistant.entity.DailyUsage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface DailyUsageRepository
        extends JpaRepository<DailyUsage, Long> {

    Optional<DailyUsage> findByUserIdAndUsageDate(
            Long userId,
            LocalDate usageDate
    );
}
