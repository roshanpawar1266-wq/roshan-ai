package com.personalai.assistant.exception;

import java.time.LocalDateTime;

public class ApiError {

    private int status;
    private String error;
    private String message;

    // Constructor

    public ApiError(int status,String error, String message,LocalDateTime localDateTime){
        this.status =   status;
        this.error  =   error;
        this.message    =   message;
        this.timestamp  =   localDateTime;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    private LocalDateTime timestamp;
}