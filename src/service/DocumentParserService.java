// src/main/java/com/example/resumescorer/service/DocumentParserService.java
package com.example.resumescorer.service;

import com.example.resumescorer.service.exception.InvalidResumeException;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
@Slf4j
public class DocumentParserService {
    
    public String extractTextFromPdf(Path filePath) {
        if (!Files.exists(filePath)) {
            throw new InvalidResumeException("File not found: " + filePath);
        }
        
        try (InputStream stream = Files.newInputStream(filePath)) {
            Parser parser = new AutoDetectParser();
            BodyContentHandler handler = new BodyContentHandler(-1); // -1 for no limit
            Metadata metadata = new Metadata();
            ParseContext context = new ParseContext();
            
            parser.parse(stream, handler, metadata, context);
            
            String extractedText = handler.toString();
            
            // Basic validation
            if (extractedText == null || extractedText.trim().isEmpty()) {
                throw new InvalidResumeException("No text could be extracted from the PDF");
            }
            
            log.info("Successfully extracted text from PDF. Text length: {}", extractedText.length());
            return extractedText;
            
        } catch (IOException e) {
            throw new InvalidResumeException("Failed to read PDF file", e);
        } catch (SAXException | TikaException e) {
            throw new InvalidResumeException("Failed to parse PDF content", e);
        } catch (Exception e) {
            throw new InvalidResumeException("Unexpected error while parsing PDF", e);
        }
    }
    
    public String cleanAndNormalizeText(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return "";
        }
        
        // Remove excessive whitespace
        String cleaned = rawText.replaceAll("\\s+", " ");
        
        // Remove non-ASCII characters but keep common symbols
        cleaned = cleaned.replaceAll("[^\\x00-\\x7F]", " ");
        
        // Normalize line endings
        cleaned = cleaned.replaceAll("\\r\\n|\\r|\\n", " ");
        
        // Remove multiple spaces
        cleaned = cleaned.replaceAll("\\s+", " ").trim();
        
        // Limit text length for AI processing (optional)
        if (cleaned.length() > 10000) {
            cleaned = cleaned.substring(0, 10000) + "... [TRUNCATED]";
        }
        
        return cleaned;
    }
}