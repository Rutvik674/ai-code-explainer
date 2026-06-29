package com.rutvik.ai_code_explainer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.core.ParameterizedTypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rutvik.ai_code_explainer.config.GeminiProperties;
import com.rutvik.ai_code_explainer.dto.AIAnalysisResult;
import com.rutvik.ai_code_explainer.enums.CodeLanguage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GeminiClientService {

    private final GeminiProperties geminiProperties;
    private final ObjectMapper objectMapper;

    public AIAnalysisResult analyzeCode(CodeLanguage language, String code) {
        if (!StringUtils.hasText(geminiProperties.getApiKey())) {
            throw new IllegalStateException("Gemini API key is missing. Please set GEMINI_API_KEY environment variable.");
        }

        String prompt = buildPrompt(language, code);

        RestClient restClient = RestClient.builder()
                .baseUrl(geminiProperties.getBaseUrl())
                .build();

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.2,
                        "responseMimeType", "application/json"
                )
        );

        Map<String, Object> response = restClient.post()
                .uri("/{model}:generateContent?key={apiKey}", geminiProperties.getModel(), geminiProperties.getApiKey())
                .body(requestBody)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        String responseText = extractText(response);

        try {
            return objectMapper.readValue(cleanJson(responseText), AIAnalysisResult.class);
        } catch (JsonProcessingException ex) {
            AIAnalysisResult fallback = new AIAnalysisResult();
            fallback.setExplanation(responseText);
            fallback.setKeyParts(List.of("Unable to parse structured key parts"));
            fallback.setTimeComplexity("Not detected");
            fallback.setSpaceComplexity("Not detected");
            fallback.setOptimizedCode(code);
            fallback.setOptimizationSummary("The AI response could not be parsed into structured JSON.");
            return fallback;
        }
    }

    private String buildPrompt(CodeLanguage language, String code) {
        return """
                You are a senior software engineer reviewing a code snippet.

                Analyze only the provided code.
                Do not assume missing files, hidden functions, external APIs, or runtime behavior.
                If something is uncertain, say it clearly.
                Keep the explanation simple and accurate.

                Return only valid JSON with these fields:
                {
                  "explanation": "2 to 4 plain-English sentences explaining what the code does",
                  "keyParts": ["important functions, loops, conditions, or logic blocks"],
                  "timeComplexity": "Big-O time complexity, or Not detectable",
                  "spaceComplexity": "Big-O space complexity, or Not detectable",
                  "optimizedCode": "optimized version of the code, or same code if already optimal",
                  "optimizationSummary": "short explanation of what changed and why"
                }

                Language: %s

                Code:
                %s
                """.formatted(language.name(), code);
    }

    @SuppressWarnings("unchecked")
    private String extractText(Map<String, Object> response) {
        List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");

        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalStateException("Gemini returned no candidates.");
        }

        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");

        if (parts == null || parts.isEmpty()) {
            throw new IllegalStateException("Gemini returned no text parts.");
        }

        return String.valueOf(parts.get(0).get("text"));
    }

    private String cleanJson(String text) {
        return text
                .replace("```json", "")
                .replace("```", "")
                .trim();
    }
}