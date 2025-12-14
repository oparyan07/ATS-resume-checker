// src/test/java/com/example/resumescorer/DocumentParserServiceTest.java
package com.example.resumescorer;

import com.example.resumescorer.service.DocumentParserService;
import com.example.resumescorer.service.exception.InvalidResumeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DocumentParserServiceTest {
    
    private DocumentParserService documentParserService;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        documentParserService = new DocumentParserService();
    }
    
    @Test
    void testCleanAndNormalizeText_RemovesExcessWhitespace() {
        // Arrange
        String input = "  Hello    World  \n\n\nTest  ";
        
        // Act
        String result = documentParserService.cleanAndNormalizeText(input);
        
        // Assert
        assertEquals("Hello World Test", result);
    }
    
    @Test
    void testCleanAndNormalizeText_HandlesNull() {
        // Act
        String result = documentParserService.cleanAndNormalizeText(null);
        
        // Assert
        assertEquals("", result);
    }
    
    @Test
    void testExtractTextFromPdf_FileNotFound() {
        // Arrange
        Path nonExistentFile = tempDir.resolve("nonexistent.pdf");
        
        // Act & Assert
        assertThrows(InvalidResumeException.class, () -> {
            documentParserService.extractTextFromPdf(nonExistentFile);
        });
    }
    
    // Note: Actual PDF parsing test would require a real PDF file
    // This is typically done with integration tests
}