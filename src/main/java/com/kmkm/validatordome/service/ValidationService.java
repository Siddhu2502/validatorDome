package com.kmkm.validatordome.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.kmkm.validatordome.dto.KycDataPayload;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class ValidationService {
    private final Client geminiClient;
    private final String modelName;
    private final ObjectMapper objectMapper;

    public ValidationService(Client geminiClient, @Value("${gemini.model.name}") String modelName) {
        this.geminiClient = geminiClient;
        this.modelName = modelName;
        this.objectMapper = new ObjectMapper();
    }

    public Map<String, Object> performValidation(KycDataPayload payload) {
        String validationPrompt = """
            You are a meticulous KYC verification officer AI. Your task is to compare the data extracted from three different documents and determine if they belong to the same person.
            Pay close attention to names and dates of birth. Minor spelling variations in names (e.g., 'Suresh' vs 'Sures') are acceptable.

            Here is the data:
            - From Aadhaar Card: %s
            - From PAN Card: %s
            - From 10th Grade Marksheet: %s

            Perform these critical checks:
            1. Does the Full Name on the Aadhaar card substantially match the Full Name on the PAN card?
            2. Does the Date of Birth on the PAN card substantially match the Date of Birth on the Marksheet?

            Based on your analysis, provide a final verdict in a strict JSON format. Do not provide any other text, comments, or explanations outside of the JSON structure. The JSON object MUST have two keys: "status" and "reason".
            - If all checks pass, "status" must be "APPROVED".
            - If any check fails, "status" must be "REJECTED".
            - The "reason" key must briefly explain your decision (e.g., "All data is consistent." or "REJECTED: Name mismatch between Aadhaar and PAN.").

            Your entire response should only be the JSON object.
            """.formatted(payload.aadhaarData(), payload.panData(), payload.marksheetData());
        
        try {
            System.out.println("Sending validation request to Gemini...");
            GenerateContentResponse response = this.geminiClient.models
                    .generateContent(this.modelName, validationPrompt, null);
            
            String rawAiResponse = response.text();
            System.out.println("Received RAW AI response: " + rawAiResponse);

            // === THE FIX: Sanitize the AI's response before parsing ===
            String sanitizedJson = sanitizeJsonString(rawAiResponse);
            System.out.println("SANITIZED JSON for parsing: " + sanitizedJson);

            // Parse the CLEANED JSON string into a Map
            Map<String, Object> validationResult = objectMapper.readValue(sanitizedJson, new TypeReference<>() {});

            if ("APPROVED".equals(validationResult.get("status"))) {
                String kmkmId = "KMKM-" + UUID.randomUUID().toString().toUpperCase();
                validationResult.put("kmkmId", kmkmId);
            }
            
            return validationResult;

        } catch (Exception e) {
            e.printStackTrace();
            return Map.of(
                "status", "ERROR",
                "reason", "Failed to get a valid response from the validation AI.",
                "details", e.getMessage()
            );
        }
    }
    
    // === NEW HELPER METHOD TO CLEAN THE AI RESPONSE ===
    private String sanitizeJsonString(String rawResponse) {
        // Trim whitespace from the start and end
        String trimmed = rawResponse.trim();
        
        // Find the first '{' and the last '}'
        int firstBrace = trimmed.indexOf('{');
        int lastBrace = trimmed.lastIndexOf('}');

        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            // Extract the substring that looks like a JSON object
            return trimmed.substring(firstBrace, lastBrace + 1);
        }

        // If we can't find a valid JSON object structure, return the original trimmed string
        // and let the parser fail, which is useful for debugging.
        return trimmed;
    }
}