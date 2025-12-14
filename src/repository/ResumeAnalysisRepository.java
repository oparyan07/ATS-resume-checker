// src/main/java/com/example/resumescorer/repository/ResumeAnalysisRepository.java
package com.example.resumescorer.repository;

import com.example.resumescorer.entity.ResumeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {
    
    List<ResumeAnalysis> findByCandidateIdOrderByAnalyzedAtDesc(Long candidateId);
    
    @Query(value = """
        SELECT ra.* FROM resume_analyses ra
        WHERE ra.analysis_json @> :skillJson
        OR ra.raw_text ILIKE %:skill%
        ORDER BY ra.ats_score DESC
        LIMIT 50
        """, nativeQuery = true)
    List<ResumeAnalysis> findBySkillInJson(
            @Param("skill") String skill,
            @Param("skillJson") String skillJson);
    
    @Query(value = """
        SELECT ra.* FROM resume_analyses ra
        WHERE ra.analysis_json ->> 'skills' LIKE %:skill%
        OR ra.analysis_json -> 'missing_keywords' @> :skillJson
        OR EXISTS (
            SELECT 1 FROM jsonb_array_elements_text(
                ra.analysis_json -> 'present_keywords'
            ) keyword
            WHERE keyword ILIKE %:skill%
        )
        """, nativeQuery = true)
    List<ResumeAnalysis> searchBySkill(@Param("skill") String skill, 
                                      @Param("skillJson") String skillJson);
    
    @Query("SELECT ra FROM ResumeAnalysis ra " +
           "ORDER BY ra.atsScore DESC NULLS LAST " +
           "LIMIT 10")
    List<ResumeAnalysis> findTop10ByOrderByAtsScoreDesc();
}