// src/main/java/com/example/resumescorer/controller/ResumeController.java
package com.example.resumescorer.controller;

import com.example.resumescorer.controller.dto.AnalysisResponse;
import com.example.resumescorer.controller.dto.LeaderboardEntry;
import com.example.resumescorer.controller.dto.UploadResponse;
import com.example.resumescorer.entity.Candidate;
import com.example.resumescorer.entity.ResumeAnalysis;
import com.example.resumescorer.service.ResumeAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Resume Analysis", description = "ATS Resume Scoring API")
public class ResumeController {
    
    private final ResumeAnalysisService resumeAnalysisService;
    
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload and analyze a resume")
    public ResponseEntity<UploadResponse> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") @NotBlank String name,
            @RequestParam("email") @NotBlank String email) {
        
        log.info("Received resume upload request: {} ({})", name, email);
        
        try {
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(UploadResponse.builder()
                                .message("File is empty")
                                .status("ERROR")
                                .build());
            }
            
            if (!file.getContentType().equals("application/pdf")) {
                return ResponseEntity.badRequest()
                        .body(UploadResponse.builder()
                                .message("Only PDF files are allowed")
                                .status("ERROR")
                                .build());
            }
            
            // Process upload
            Candidate candidate = resumeAnalysisService.processResumeUpload(name, email, file);
            
            UploadResponse response = UploadResponse.builder()
                    .candidateId(candidate.getId())
                    .message("Resume uploaded successfully. Analysis in progress.")
                    .status(candidate.getStatus().toString())
                    .build();
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error processing resume upload", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(UploadResponse.builder()
                            .message("Failed to process resume: " + e.getMessage())
                            .status("ERROR")
                            .build());
        }
    }
    
    @GetMapping("/analysis/{id}")
    @Operation(summary = "Get analysis results by ID")
    public ResponseEntity<AnalysisResponse> getAnalysis(
            @PathVariable Long id,
            @RequestParam(required = false) boolean detailed) {
        
        log.info("Fetching analysis for ID: {}", id);
        
        try {
            ResumeAnalysis analysis = resumeAnalysisService.getAnalysisById(id);
            Candidate candidate = analysis.getCandidate();
            
            AnalysisResponse response = AnalysisResponse.builder()
                    .id(analysis.getId())
                    .candidateName(candidate.getName())
                    .candidateEmail(candidate.getEmail())
                    .atsScore(analysis.getAtsScore())
                    .analyzedAt(analysis.getAnalyzedAt())
                    .fullAnalysis(analysis.getAnalysisJson())
                    .build();
            
            // Extract structured data from analysis JSON if available
            if (analysis.getAnalysisJson() != null) {
                Map<String, Object> json = analysis.getAnalysisJson();
                response.setSummary((String) json.get("summary"));
                response.setMissingKeywords((List<String>) json.get("missing_keywords"));
                response.setPresentKeywords((List<String>) json.get("present_keywords"));
                response.setStrengths((List<String>) json.get("strengths"));
                response.setImprovements((List<String>) json.get("improvements"));
                response.setSectionScores((Map<String, Integer>) json.get("section_scores"));
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error fetching analysis for ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search resumes by skill")
    public ResponseEntity<List<AnalysisResponse>> searchResumes(
            @RequestParam @NotBlank String skill) {
        
        log.info("Searching resumes by skill: {}", skill);
        
        try {
            List<ResumeAnalysis> analyses = resumeAnalysisService.searchBySkill(skill);
            
            List<AnalysisResponse> responses = analyses.stream()
                    .map(analysis -> {
                        Candidate candidate = analysis.getCandidate();
                        return AnalysisResponse.builder()
                                .id(analysis.getId())
                                .candidateName(candidate.getName())
                                .candidateEmail(candidate.getEmail())
                                .atsScore(analysis.getAtsScore())
                                .analyzedAt(analysis.getAnalyzedAt())
                                .build();
                    })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(responses);
            
        } catch (Exception e) {
            log.error("Error searching resumes by skill: {}", skill, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/leaderboard")
    @Operation(summary = "Get top 10 resumes by ATS score")
    public ResponseEntity<List<LeaderboardEntry>> getLeaderboard() {
        
        log.info("Fetching leaderboard");
        
        try {
            List<ResumeAnalysis> topAnalyses = resumeAnalysisService.getLeaderboard();
            
            List<LeaderboardEntry> leaderboard = topAnalyses.stream()
                    .map(analysis -> {
                        Candidate candidate = analysis.getCandidate();
                        String topSkills = extractTopSkills(analysis);
                        
                        return LeaderboardEntry.builder()
                                .analysisId(analysis.getId())
                                .candidateName(candidate.getName())
                                .candidateEmail(candidate.getEmail())
                                .atsScore(analysis.getAtsScore())
                                .analyzedAt(analysis.getAnalyzedAt())
                                .topSkills(topSkills)
                                .build();
                    })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(leaderboard);
            
        } catch (Exception e) {
            log.error("Error fetching leaderboard", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    private String extractTopSkills(ResumeAnalysis analysis) {
        if (analysis.getAnalysisJson() == null) {
            return "N/A";
        }
        
        try {
            List<String> presentKeywords = (List<String>) analysis.getAnalysisJson().get("present_keywords");
            if (presentKeywords != null && !presentKeywords.isEmpty()) {
                return String.join(", ", presentKeywords.subList(0, Math.min(5, presentKeywords.size())));
            }
        } catch (Exception e) {
            log.warn("Failed to extract top skills from analysis", e);
        }
        
        return "N/A";
    }
}