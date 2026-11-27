package com.personalai.assistant.controller;

import com.personalai.assistant.entity.ChatMessage;
import com.personalai.assistant.entity.Conversation;
import com.personalai.assistant.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
public class ChatController {

    private final ChatService   chatService;

    public ChatController(ChatService   chatService){
        this.chatService    =   chatService;

    }


    @GetMapping("/api/chat")
    public String chat(){
        return "Hello! Your Personal AI chatbot is ready!";

    }

    @PostMapping("/api/chat")
    public ChatResponse chat(@RequestBody ChatRequest chatRequest) {
        return chatService.processMessage(chatRequest.getMessage(),
                chatRequest.getConversationId());
    }

    @PostMapping("/api/conversations")
    public Conversation createConversation() {
        return chatService.createConversation();
    }


    @GetMapping("/api/conversations")
    public List<Conversation> getAllConversations() {
        return chatService.getAllConversations();
    }





    @GetMapping("/api/chat/history")
    public List<ChatMessage> getChatHistory(){
        return chatService.getChatHistory();
    }


    @GetMapping("/api/chat/history/{conversationId}")
    public List<ChatMessage> getChatHistoryByConversationId(
            @PathVariable Long conversationId){
        return chatService.getChatHistoryByConversationId(conversationId);
    }



    @GetMapping("/api/chat/{id}")
    public ResponseEntity<ChatMessage> getChatById(@PathVariable Long id) {

        ChatMessage chatMessage = chatService.getChatById(id);

        return ResponseEntity.ok(chatMessage);
    }

    @GetMapping("/api/conversations/{id}")
    public ResponseEntity<Conversation> getConversationById(
            @PathVariable Long id) {

        Conversation conversation = chatService.getConversationById(id);

        return ResponseEntity.ok(conversation);
    }


    @DeleteMapping("/api/chat/{id}")
    public ResponseEntity<String> deleteChatById(@PathVariable Long id) {

        chatService.deleteChatById(id);
        return ResponseEntity.ok("Chat Deleted Succesfully");
    }

    @DeleteMapping("/api/conversations/{id}")
    public ResponseEntity<String> deleteConversationById(@PathVariable Long id) {

        chatService.deleteConversationById(id);

        return ResponseEntity.ok("Conversation deleted successfully");
    }



    @PutMapping("/api/chat/{id}")
    public ResponseEntity<ChatMessage>  updateChatById(
            @PathVariable Long  id,
            @RequestBody    ChatRequest chatrequest) {

        ChatMessage updatedChat = chatService.updateChatById(id, chatrequest.getMessage());
        return ResponseEntity.ok(updatedChat);
    }
}
