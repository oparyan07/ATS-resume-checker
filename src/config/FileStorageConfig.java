// src/main/java/com/example/resumescorer/config/FileStorageConfig.java
package com.example.resumescorer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "file")
@Data
public class FileStorageConfig {
    private String uploadDir;
    private int maxSizeMb;
}