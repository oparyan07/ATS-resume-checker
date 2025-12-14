// src/main/java/com/example/resumescorer/service/exception/ResumeNotFoundException.java
package com.example.resumescorer.service.exception;

public class ResumeNotFoundException extends RuntimeException {
    public ResumeNotFoundException(String message) {
        super(message);
    }
}