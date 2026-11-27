
package com.personalai.assistant.service;

import com.personalai.assistant.entity.Memory;
import com.personalai.assistant.exception.ChatNotFoundException;
import com.personalai.assistant.repository.MemoryRepository;
import com.personalai.assistant.ai.AiProvider;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.HashMap;

import com.personalai.assistant.entity.User;
import com.personalai.assistant.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MemoryService {

    private final MemoryRepository memoryRepository;
    private final AiProvider aiProvider;
    private final UserRepository    userRepository;


    public MemoryService(MemoryRepository memoryRepository,
                         AiProvider aiProvider, UserRepository userRepository) {
        this.memoryRepository = memoryRepository;
        this.aiProvider = aiProvider;
        this.userRepository =   userRepository;

    }

    private User getCurrentUser() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }


    public void extractAndSaveMemory(String message) {

        String prompt = """
                Identify important personal information from the user's message.
                
                Extract only useful facts that may be relevant in future conversations.
                If there is no useful personal information, return NONE.
                
                Return each fact on a separate line.
                
                User message:
                """ + message;

        String extractedMemory = aiProvider.generateResponse(prompt);

        if (extractedMemory == null ||
                extractedMemory.trim().equalsIgnoreCase("NONE") ||
                extractedMemory.trim().isEmpty()) {
            return;
        }

        String[] memories = extractedMemory.split("\\n");

        for (String memory : memories) {
            if (!memory.trim().isEmpty()) {
                String cleanMemory = memory.trim()
                        .replaceFirst("^[-*•]\\s*", "")
                        .replaceFirst("^\\d+[.)]\\s*", "");


                if (!cleanMemory.isBlank()) {
                    saveMemory(cleanMemory);
                }
            }
        }
    }
    public Memory saveMemory(String content) {

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Memory content cannot be empty");
        }

        content = content.trim();

        User user = getCurrentUser();

        if (memoryRepository.existsByUserIdAndContentIgnoreCase(
                user.getId(), content)) {
            return null;
        }

        Memory memory = new Memory();
        memory.setContent(content);
        memory.setCreatedAt(LocalDateTime.now());
        memory.setUser(user);

        return memoryRepository.save(memory);
    }

    public List<Memory> getAllMemories() {
        User user = getCurrentUser();

        return memoryRepository.findByUserId(user.getId());
    }


    public Memory updateMemory(Long id, String content) {

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Memory content cannot be empty");
        }

        User user = getCurrentUser();

        Memory memory = memoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ChatNotFoundException("Memory not found with id: " + id)
                );
        memory.setContent(content.trim());

        return memoryRepository.save(memory);
    }


    public void deleteMemory(Long id) {

        User user = getCurrentUser();

        Memory memory = memoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ChatNotFoundException("Memory not found with id: " + id)
                );

        memoryRepository.delete(memory);
    }



    public String getMemoryContext(String message, Long userId) {


        String lowerMessage = message.toLowerCase();

        // Handle questions about learning preferences
        if (lowerMessage.contains("learning preferences")
                || lowerMessage.contains("teach me")
                || lowerMessage.contains("how should you teach")
                || lowerMessage.contains("learning style")
                || lowerMessage.contains("learning approach"))
                {



                    List<Memory> memories =
                            memoryRepository.findByUserIdAndContentContainingIgnoreCase(
                                    userId, "prefer");

            StringBuilder context = new StringBuilder();

            for (Memory memory : memories) {
                context.append(memory.getContent()).append("\n");
            }

            return context.toString();
        }


        List<Memory> allMemories =
                memoryRepository.findByUserId(userId);
        Map<Memory, Integer> scores = new HashMap<>();

        for (Memory memory : allMemories) {

            int score = calculateScore(lowerMessage, memory.getContent());

            if (score > 0) {
                scores.put(memory, score);
            }
        }

        StringBuilder context = new StringBuilder();

        scores.entrySet().stream()
                .sorted(Map.Entry.<Memory, Integer>comparingByValue().reversed())
                .limit(3)
                .forEach(entry ->
                        context.append(entry.getKey().getContent()).append("\n")
                );

        return context.toString();




    }

    private String normalizeWord(String word) {

        if (word.endsWith("ies") && word.length() > 4) {
            return word.substring(0, word.length() - 3) + "y";
        }

        if (word.endsWith("s") && word.length() > 3) {
            return word.substring(0, word.length() - 1);
        }

        if (word.endsWith("ing") && word.length() > 5) {
            return word.substring(0, word.length() - 3);
        }

        if (word.endsWith("ed") && word.length() > 4) {
            return word.substring(0, word.length() - 2);
        }

        return word;
    }

    private int calculateScore(String message, String memoryContent) {

        int score = 0;

        List<String> stopWords = List.of(
                "what", "do", "i", "know", "about",
                "am", "the", "my", "is", "are",
                "how", "which", "you", "your"
        );


        String[] keywords = message.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .split("\\s+");

        String memory = memoryContent.toLowerCase();

        String[] memoryWords = memory.split("[^a-z0-9]+");

        for (String keyword : keywords) {

            if (keyword.length() >= 2
                    && !stopWords.contains(keyword)) {

                for (String memoryWord : memoryWords) {

                    if (normalizeWord(keyword).equals(normalizeWord(memoryWord))) {

                        if (keyword.length() >= 6) {
                            score += 3;
                        } else if (keyword.length() >= 4) {
                            score += 2;
                        } else {
                            score++;
                        }

                        break;
                    }


                    }

                    }
                }



        return score;
    }
}
