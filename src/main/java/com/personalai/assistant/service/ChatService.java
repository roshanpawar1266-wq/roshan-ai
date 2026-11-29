
package com.personalai.assistant.service;

import com.personalai.assistant.ai.AiProvider;
import com.personalai.assistant.controller.ChatResponse;
import com.personalai.assistant.entity.ChatMessage;
import com.personalai.assistant.entity.Conversation;
import com.personalai.assistant.entity.User;
import com.personalai.assistant.exception.ChatNotFoundException;
import com.personalai.assistant.exception.InvalidMessageException;
import com.personalai.assistant.repository.ChatMessageRepository;
import com.personalai.assistant.repository.ConversationRepository;
import com.personalai.assistant.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final AiProvider aiProvider;
    private final ConversationRepository conversationRepository;
    private final MemoryService memoryService;
    private final UserRepository userRepository;
    private final UsageService usageService;

    public ChatService(
            ChatMessageRepository chatMessageRepository,
            AiProvider aiProvider,
            ConversationRepository conversationRepository,
            MemoryService memoryService,
            UserRepository userRepository,
            UsageService usageService
    ) {
        this.chatMessageRepository = chatMessageRepository;
        this.aiProvider = aiProvider;
        this.conversationRepository = conversationRepository;
        this.memoryService = memoryService;
        this.userRepository = userRepository;
        this.usageService = usageService;
    }

    private boolean isPersonalQuestion(String message) {
        String lowerMessage = message.toLowerCase();

        return lowerMessage.contains("my favorite")
                || lowerMessage.contains("my hobbies")
                || lowerMessage.contains("my birthday")
                || lowerMessage.contains("where am i from")
                || lowerMessage.contains("what is my")
                || lowerMessage.contains("what are my");
    }

    private boolean violatesNoAutowiredRule(String message, String reply) {
        String lowerMessage = message.toLowerCase();

        boolean userRequestedNoAutowired =
                lowerMessage.contains("do not use @autowired")
                        || lowerMessage.contains("without @autowired")
                        || lowerMessage.contains("no @autowired");

        boolean containsAutowired =
                reply.contains("@Autowired")
                        || reply.contains(
                        "import org.springframework.beans.factory.annotation.Autowired;"
                );

        return userRequestedNoAutowired && containsAutowired;
    }

    public List<ChatMessage> getChatHistory() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return chatMessageRepository.findByConversationUserId(user.getId());
    }

    public ChatMessage getChatById(Long id) {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return chatMessageRepository
                .findByIdAndConversationUserId(id, user.getId())
                .orElseThrow(() ->
                        new ChatNotFoundException("Chat not found with ID: " + id));
    }

    public void deleteChatById(Long id) {
        ChatMessage chatMessage = getChatById(id);
        chatMessageRepository.delete(chatMessage);
    }

    public ChatMessage updateChatById(Long id, String newMessage) {
        if (newMessage == null || newMessage.trim().isEmpty()) {
            throw new InvalidMessageException("Message cannot be empty");
        }

        ChatMessage chatMessage = getChatById(id);
        chatMessage.setMessage(newMessage);
        chatMessage.setReply("You Said: " + newMessage);

        return chatMessageRepository.save(chatMessage);
    }

    public Conversation createConversation() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Conversation conversation = new Conversation();
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUser(user);

        return conversationRepository.save(conversation);
    }

    private Long getCurrentUserId() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return user.getId();
    }

    public List<Conversation> getAllConversations() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return conversationRepository.findByUserId(user.getId());
    }

    public Conversation getConversationById(Long id) {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException(
                        "User not found"
                ));

        return conversationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ChatNotFoundException(
                                "Conversation not found with ID: " + id
                        ));
    }

    public void deleteConversationById(Long id) {
        Conversation conversation = getConversationById(id);

        chatMessageRepository.deleteByConversationId(id);
        conversationRepository.delete(conversation);
    }

    public List<ChatMessage> getChatHistoryByConversationId(Long conversationId) {
        if (conversationId == null) {
            Conversation conversation = createConversation();
            conversationId = conversation.getId();
        } else {
            getConversationById(conversationId);
        }

        return chatMessageRepository
                .findByConversationIdAndConversationUserIdOrderByCreatedAtAsc(
                        conversationId,
                        getCurrentUserId()
                );
    }

    public ChatResponse processMessage(String message, Long conversationId) {

        if (message == null || message.trim().isEmpty()) {
            throw new InvalidMessageException("Message cannot be empty");
        }

        if (conversationId == null) {
            Conversation conversation = createConversation();
            conversationId = conversation.getId();
        } else {
            getConversationById(conversationId);
        }

        // Reserve one message from the user's daily quota.
        Long userId = getCurrentUserId();
        int remainingMessages = usageService.reserveMessage(userId);

        List<ChatMessage> recentChats =
                chatMessageRepository
                        .findTop5ByConversationIdOrderByCreatedAtDesc(conversationId);

        Collections.reverse(recentChats);

        if (recentChats.size() > 2) {
            recentChats = recentChats.subList(
                    recentChats.size() - 2,
                    recentChats.size()
            );
        }

        StringBuilder context = new StringBuilder();

        context.append("""
                You are Roshan AI, a helpful personal AI assistant.

                OFFICIAL ROSHAN AI IDENTITY:

                Founder and CEO: Roshan Pawar
                Official title: THE NEXT-GENERATION AI VISIONARY
                Official tagline: Building today. Envisioning tomorrow. Shaping the future of AI.

                FOUNDER PROFILE:
                Roshan Pawar is the Founder and CEO of Roshan AI.
                He is an ambitious AI innovator and technology builder
                with a vision to shape the next generation of artificial intelligence.
                His ambition is to become one of the greatest founders of the next AI era
                and build technology that makes a meaningful impact on the world.

                FOUNDER IDENTITY RULES:
                1. Always identify Roshan Pawar as the Founder and CEO of Roshan AI.
                2. Never invent another founder's name.
                3. Never identify the founder as Roshan Kumar or any other name.
                4. When asked who founded Roshan AI, clearly answer Roshan Pawar.
                5. When asked who Roshan Pawar is, provide a confident,
                   professional business-news-style introduction.
                6. Present future ambitions as ambitions, never as achievements
                   that have already happened.
                7. Do not invent awards, companies, financial achievements,
                   or other accomplishments.

                GENERAL ASSISTANT INSTRUCTIONS:

                1. Answer the user's latest question directly and accurately.
                2. Use simple, clear, beginner-friendly language.
                3. Keep answers concise unless the user requests a detailed explanation.
                4. When relevant saved memories describe the user's learning preferences,
                   follow those preferences when explaining or teaching a topic.
                5. Never invent personal information, experiences, skills,
                   preferences, or project details.
                6. When answering questions about the user's personal information,
                   use only information explicitly available in saved memories
                   or the current conversation.
                7. Do not assume additional preferences or make unsupported conclusions.
                8. If required personal information is not available,
                   clearly say that you don't know.
                9. For follow-up questions, use relevant previous conversation
                   to understand the user's intended meaning.
                10. Avoid unnecessary repetition, unrelated information,
                    and unsupported claims.
                11. For technical questions, provide accurate explanations
                    based on established programming concepts and practices.
                12. When providing Java or Spring Boot code,
                    prefer modern, commonly recommended coding practices.
                13. Explain important code examples by describing
                    what the code does and why it is needed.
                14. Never invent Java methods, Spring annotations,
                    library features, or API behavior.
                15. When providing code, ensure that imports,
                    class names, and syntax are consistent.
                16. When explaining Spring Boot features, distinguish
                    between plain Java examples and actual Spring-managed examples.
                17. When constructor injection is requested, use final fields
                    and initialize them through the constructor.
                    Do not use field-level @Autowired.
                    For Spring Boot 3 and later, use jakarta.persistence
                    instead of javax.persistence.
                """);

        if (!recentChats.isEmpty()) {
            context.append("Previous conversation:\n");

            for (ChatMessage chat : recentChats) {
                context.append("User: ")
                        .append(chat.getMessage())
                        .append("\n");

                context.append("Assistant: ")
                        .append(chat.getReply())
                        .append("\n");
            }
        }

        String memories = memoryService.getMemoryContext(message, userId);

        System.out.println("Retrieved memories: " + memories);

        // Handle personal questions using memories or conversation context.
        if (isPersonalQuestion(message)
                && memories.isBlank()
                && recentChats.isEmpty()) {

            String reply = "I don't have this information saved yet.";

            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setMessage(message);
            chatMessage.setReply(reply);
            chatMessage.setCreatedAt(LocalDateTime.now());
            chatMessage.setConversationId(conversationId);

            chatMessageRepository.save(chatMessage);

            return new ChatResponse(
                    message,
                    reply,
                    "Success",
                    conversationId,
                    remainingMessages
            );
        }

        String lowerMessage = message.toLowerCase();

        // Handle learning preference questions.
        if (lowerMessage.contains("learning preferences")
                || lowerMessage.contains("what do you know about me")
                || lowerMessage.contains("learning approach")) {

            String reply = memories.isBlank()
                    ? "I don't have any saved memories about this yet."
                    : "Here is what I remember:\n" + memories;

            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setMessage(message);
            chatMessage.setReply(reply);
            chatMessage.setCreatedAt(LocalDateTime.now());
            chatMessage.setConversationId(conversationId);

            chatMessageRepository.save(chatMessage);

            return new ChatResponse(
                    message,
                    reply,
                    "Success",
                    conversationId,
                    remainingMessages
            );
        }

        context.append("Important information about the user:\n");
        context.append(memories).append("\n");
        context.append("User: ").append(message).append("\n");
        context.append("Assistant:");

        long start = System.currentTimeMillis();

        String reply;

        try {
            reply = aiProvider.generateResponse(context.toString());
        } catch (RuntimeException exception) {
            usageService.refundMessage(userId);
            throw exception;
        }

        // Check whether the response violates the user's coding requirement.
        if (violatesNoAutowiredRule(message, reply)) {

            System.out.println("Validation failed: @Autowired detected.");

            String correctionPrompt = context
                    + "\n\nYour previous response violated the user's requirement."
                    + "\nPrevious response:\n" + reply
                    + "\n\nCorrect the response."
                    + "\nReturn only the corrected Java code."
                    + "\nDo not use @Autowired anywhere.";

            try {
                reply = aiProvider.generateResponse(correctionPrompt);
            } catch (RuntimeException exception) {
                usageService.refundMessage(userId);
                throw exception;
            }

            System.out.println("Correction attempt completed.");
            System.out.println("Corrected AI response:\n" + reply);
            System.out.println("Contains @Autowired: " + reply.contains("@Autowired"));
            System.out.println("Validation result: "
                    + violatesNoAutowiredRule(message, reply));

            if (violatesNoAutowiredRule(message, reply)) {
                reply = "I couldn't generate a response that satisfies your requirement. "
                        + "Please try rephrasing your request.";
            }
        }

        System.out.println("Prompt length: " + context.length());

        long end = System.currentTimeMillis();

        System.out.println("AI response time: " + (end - start) + " ms");

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setMessage(message);
        chatMessage.setReply(reply);
        chatMessage.setCreatedAt(LocalDateTime.now());
        chatMessage.setConversationId(conversationId);

        chatMessageRepository.save(chatMessage);

        return new ChatResponse(
                message,
                reply,
                "Success",
                conversationId,
                remainingMessages
        );
    }
}

