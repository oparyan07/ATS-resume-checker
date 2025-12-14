// src/main/java/com/example/resumescorer/ResumeScorerApplication.java
package com.example.resumescorer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ResumeScorerApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ResumeScorerApplication.class, args);
    }
}