// src/main/java/com/example/resumescorer/config/AsyncConfig.java
package com.example.resumescorer.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync
public class AsyncConfig {
    // Async processing enabled for resume analysis
}