// src/main/java/com/example/resumescorer/controller/dto/AnalysisResponse.java
package com.example.resumescorer.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnalysisResponse {
    private Long id;
    private String candidateName;
    private String candidateEmail;
    private Integer atsScore;
    private String summary;
    private List<String> missingKeywords;
    private List<String> presentKeywords;
    private List<String> strengths;
    private List<String> improvements;
    private Map<String, Integer> sectionScores;
    private LocalDateTime analyzedAt;
    private Map<String, Object> fullAnalysis;
}