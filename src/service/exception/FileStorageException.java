// src/main/java/com/example/resumescorer/service/exception/FileStorageException.java
package com.example.resumescorer.service.exception;

public class FileStorageException extends RuntimeException {
    public FileStorageException(String message) {
        super(message);
    }
    
    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}