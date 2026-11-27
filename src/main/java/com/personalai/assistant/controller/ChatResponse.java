
package com.personalai.assistant.controller;

public class ChatResponse {

    private String message;
    private String reply;
    private String status;
    private Long conversationId;
    private Integer remainingMessages;

    // Constructor with 3 arguments
    public ChatResponse(String message, String reply, String status) {
        this.message = message;
        this.reply = reply;
        this.status = status;
    }

    // Constructor with 4 arguments
    public ChatResponse(
            String message,
            String reply,
            String status,
            Long conversationId
    ) {
        this.message = message;
        this.reply = reply;
        this.status = status;
        this.conversationId = conversationId;
    }

    // Constructor with 5 arguments
    public ChatResponse(
            String message,
            String reply,
            String status,
            Long conversationId,
            Integer remainingMessages
    ) {
        this.message = message;
        this.reply = reply;
        this.status = status;
        this.conversationId = conversationId;
        this.remainingMessages = remainingMessages;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public Integer getRemainingMessages() {
        return remainingMessages;
    }

    public void setRemainingMessages(Integer remainingMessages) {
        this.remainingMessages = remainingMessages;
    }
}

