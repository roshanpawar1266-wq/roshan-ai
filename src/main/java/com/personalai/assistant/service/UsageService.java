
package com.personalai.assistant.service;

import com.personalai.assistant.entity.DailyUsage;
import com.personalai.assistant.entity.User;
import com.personalai.assistant.exception.DailyLimitExceededException;
import com.personalai.assistant.repository.DailyUsageRepository;
import com.personalai.assistant.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.personalai.assistant.exception.DailyLimitExceededException;


import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class UsageService {

    private static final int DAILY_LIMIT = 20;

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final DailyUsageRepository dailyUsageRepository;
    private final UserRepository userRepository;

    public UsageService(
            DailyUsageRepository dailyUsageRepository,
            UserRepository userRepository
    ) {
        this.dailyUsageRepository = dailyUsageRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public int reserveMessage(Long userId) {

        // Lock this user's database row.
        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Get today's date using Indian time.
        LocalDate today = LocalDate.now(INDIA_ZONE);

        // Find today's usage record or create one.
        DailyUsage usage = dailyUsageRepository
                .findByUserIdAndUsageDate(userId, today)
                .orElseGet(() -> {
                    DailyUsage newUsage = new DailyUsage();
                    newUsage.setUser(user);
                    newUsage.setUsageDate(today);
                    newUsage.setMessageCount(0);
                    return newUsage;
                });

        // Stop the request if the limit is reached.
        if (usage.getMessageCount() >= DAILY_LIMIT) {
            throw new DailyLimitExceededException(
                    "Daily message limit reached. Try again tomorrow."
            );
        }

        // Reserve one message.
        usage.setMessageCount(usage.getMessageCount() + 1);
        dailyUsageRepository.save(usage);

        // Return remaining messages.
        return DAILY_LIMIT - usage.getMessageCount();
    }

    @Transactional
    public void refundMessage(Long userId) {

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        LocalDate today = LocalDate.now(INDIA_ZONE);

        dailyUsageRepository
                .findByUserIdAndUsageDate(userId, today)
                .ifPresent(usage -> {
                    if (usage.getMessageCount() > 0) {
                        usage.setMessageCount(
                                usage.getMessageCount() - 1
                        );
                        dailyUsageRepository.save(usage);
                    }
                });
    }
}
