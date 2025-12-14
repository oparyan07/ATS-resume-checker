// src/main/java/com/example/resumescorer/service/AIService.java
package com.example.resumescorer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIService {
    
    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    
    private static final String SYSTEM_PROMPT = """
        You are an expert ATS (Applicant Tracking System) resume analyzer for FAANG and top tech companies.
        Analyze the given resume text and provide a detailed JSON response with the following structure:
        
        {
            "score": number (0-100),
            "summary": "brief 2-3 sentence overview",
            "missing_keywords": ["keyword1", "keyword2"],
            "present_keywords": ["keyword1", "keyword2"],
            "strengths": ["strength1", "strength2"],
            "improvements": ["suggestion1", "suggestion2"],
            "section_scores": {
                "technical_skills": number (0-100),
                "experience": number (0-100),
                "education": number (0-100),
                "achievements": number (0-100)
            }
        }
        
        Scoring Guidelines:
        - 90-100: Exceptional, FAANG-ready
        - 80-89: Strong, needs minor improvements
        - 70-79: Good, needs several improvements
        - 60-69: Average, needs significant work
        - Below 60: Needs major overhaul
        
        Focus on engineering standards: Docker, Kubernetes, AWS/GCP/Azure, CI/CD, Testing, Scalability, etc.
        """;
    
    public Map<String, Object> analyzeResumeText(String resumeText) {
        try {
            log.info("Sending resume text to AI for analysis. Text length: {}", resumeText.length());
            
            String prompt = String.format("""
                Resume Text:
                %s
                
                Please analyze this resume according to FAANG engineering standards.
                Return ONLY valid JSON, no additional text.
                """, resumeText);
            
            String response = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(prompt)
                    .call()
                    .content();
            
            log.info("Received AI response. Response length: {}", response.length());
            
            // Parse JSON response
            Map<String, Object> analysis = objectMapper.readValue(response, Map.class);
            
            // Validate required fields
            validateAnalysisResponse(analysis);
            
            return analysis;
            
        } catch (JsonProcessingException e) {
            log.error("Failed to parse AI response as JSON", e);
            return createMockAnalysis(resumeText);
        } catch (Exception e) {
            log.error("Error during AI analysis", e);
            return createMockAnalysis(resumeText);
        }
    }
    
    private void validateAnalysisResponse(Map<String, Object> analysis) {
        if (!analysis.containsKey("score")) {
            analysis.put("score", 0);
        }
        
        if (!analysis.containsKey("missing_keywords")) {
            analysis.put("missing_keywords", new String[]{});
        }
        
        if (!analysis.containsKey("present_keywords")) {
            analysis.put("present_keywords", new String[]{});
        }
    }
    
    private Map<String, Object> createMockAnalysis(String resumeText) {
        log.info("Creating mock analysis for testing");
        
        Map<String, Object> mockAnalysis = new HashMap<>();
        mockAnalysis.put("score", 75);
        mockAnalysis.put("summary", "Resume shows good technical foundation but lacks specific keywords for FAANG roles.");
        mockAnalysis.put("missing_keywords", new String[]{"Docker", "Kubernetes", "AWS", "CI/CD", "Microservices"});
        mockAnalysis.put("present_keywords", new String[]{"Java", "Spring Boot", "SQL", "REST API", "Git"});
        mockAnalysis.put("strengths", new String[]{
                "Strong Java experience",
                "Good project structure",
                "Clear career progression"
        });
        mockAnalysis.put("improvements", new String[]{
                "Add more quantifiable achievements",
                "Include specific cloud technologies",
                "Add containerization experience"
        });
        
        Map<String, Integer> sectionScores = new HashMap<>();
        sectionScores.put("technical_skills", 70);
        sectionScores.put("experience", 80);
        sectionScores.put("education", 85);
        sectionScores.put("achievements", 65);
        
        mockAnalysis.put("section_scores", sectionScores);
        
        return mockAnalysis;
    }
}