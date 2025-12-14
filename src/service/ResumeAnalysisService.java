// src/main/java/com/example/resumescorer/service/ResumeAnalysisService.java
package com.example.resumescorer.service;

import com.example.resumescorer.entity.Candidate;
import com.example.resumescorer.entity.ResumeAnalysis;
import com.example.resumescorer.repository.CandidateRepository;
import com.example.resumescorer.repository.ResumeAnalysisRepository;
import com.example.resumescorer.service.exception.InvalidResumeException;
import com.example.resumescorer.service.exception.ResumeNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeAnalysisService {
    
    private final CandidateRepository candidateRepository;
    private final ResumeAnalysisRepository resumeAnalysisRepository;
    private final StorageService storageService;
    private final DocumentParserService documentParserService;
    private final AIService aiService;
    
    @Transactional
    public Candidate processResumeUpload(String name, String email, MultipartFile file) {
        log.info("Processing resume upload for: {} ({})", name, email);
        
        // Check if candidate exists
        Candidate candidate = candidateRepository.findByEmail(email)
                .orElseGet(() -> createNewCandidate(name, email));
        
        // Store file
        String fileName = storageService.storeFile(file);
        candidate.setFilePath(fileName);
        candidate.setStatus(Candidate.ProcessingStatus.PROCESSING);
        
        candidate = candidateRepository.save(candidate);
        
        // Start async analysis
        analyzeResumeAsync(candidate.getId());
        
        return candidate;
    }
    
    private Candidate createNewCandidate(String name, String email) {
        return Candidate.builder()
                .name(name)
                .email(email)
                .status(Candidate.ProcessingStatus.PROCESSING)
                .uploadedAt(LocalDateTime.now())
                .build();
    }
    
    @Async
    @Transactional
    public CompletableFuture<ResumeAnalysis> analyzeResumeAsync(Long candidateId) {
        try {
            log.info("Starting async analysis for candidate: {}", candidateId);
            
            Candidate candidate = candidateRepository.findById(candidateId)
                    .orElseThrow(() -> new ResumeNotFoundException("Candidate not found: " + candidateId));
            
            // Extract text from PDF
            Path filePath = storageService.loadFile(candidate.getFilePath());
            String rawText = documentParserService.extractTextFromPdf(filePath);
            String cleanedText = documentParserService.cleanAndNormalizeText(rawText);
            
            // AI Analysis
            Map<String, Object> analysisJson = aiService.analyzeResumeText(cleanedText);
            
            // Extract ATS score
            Integer atsScore = extractAtsScore(analysisJson);
            
            // Save analysis
            ResumeAnalysis resumeAnalysis = ResumeAnalysis.builder()
                    .candidate(candidate)
                    .rawText(cleanedText)
                    .atsScore(atsScore)
                    .analysisJson(analysisJson)
                    .aiModelUsed("gpt-4")
                    .analyzedAt(LocalDateTime.now())
                    .build();
            
            resumeAnalysis = resumeAnalysisRepository.save(resumeAnalysis);
            
            // Update candidate status
            candidate.setStatus(Candidate.ProcessingStatus.COMPLETED);
            candidateRepository.save(candidate);
            
            log.info("Completed analysis for candidate: {}. Score: {}", candidateId, atsScore);
            
            return CompletableFuture.completedFuture(resumeAnalysis);
            
        } catch (Exception e) {
            log.error("Failed to analyze resume for candidate: {}", candidateId, e);
            
            // Update candidate status to failed
            candidateRepository.findById(candidateId).ifPresent(candidate -> {
                candidate.setStatus(Candidate.ProcessingStatus.FAILED);
                candidateRepository.save(candidate);
            });
            
            return CompletableFuture.failedFuture(e);
        }
    }
    
    private Integer extractAtsScore(Map<String, Object> analysisJson) {
        try {
            Object scoreObj = analysisJson.get("score");
            if (scoreObj instanceof Number) {
                return ((Number) scoreObj).intValue();
            } else if (scoreObj instanceof String) {
                return Integer.parseInt((String) scoreObj);
            }
        } catch (Exception e) {
            log.warn("Failed to extract ATS score from analysis JSON", e);
        }
        return 0;
    }
    
    public ResumeAnalysis getAnalysisById(Long analysisId) {
        return resumeAnalysisRepository.findById(analysisId)
                .orElseThrow(() -> new ResumeNotFoundException("Analysis not found: " + analysisId));
    }
    
    public List<ResumeAnalysis> searchBySkill(String skill) {
        try {
            // Create JSON for skill search
            String skillJson = String.format("[\"%s\"]", skill);
            return resumeAnalysisRepository.searchBySkill(skill, skillJson);
        } catch (Exception e) {
            log.error("Error searching by skill: {}", skill, e);
            return List.of();
        }
    }
    
    public List<ResumeAnalysis> getLeaderboard() {
        return resumeAnalysisRepository.findTop10ByOrderByAtsScoreDesc();
    }
}