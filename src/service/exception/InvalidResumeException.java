// src/main/java/com/example/resumescorer/service/exception/InvalidResumeException.java
package com.example.resumescorer.service.exception;

public class InvalidResumeException extends RuntimeException {
    public InvalidResumeException(String message) {
        super(message);
    }
    
    public InvalidResumeException(String message, Throwable cause) {
        super(message, cause);
    }
}