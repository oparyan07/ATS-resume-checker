// src/main/java/com/example/resumescorer/controller/dto/UploadResponse.java
package com.example.resumescorer.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResponse {
    private Long candidateId;
    private Long analysisId;
    private String message;
    private String status;
}