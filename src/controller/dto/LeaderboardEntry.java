// src/main/java/com/example/resumescorer/controller/dto/LeaderboardEntry.java
package com.example.resumescorer.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardEntry {
    private Long analysisId;
    private String candidateName;
    private String candidateEmail;
    private Integer atsScore;
    private LocalDateTime analyzedAt;
    private String topSkills;
}