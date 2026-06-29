package com.rutvik.ai_code_explainer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rutvik.ai_code_explainer.dto.AIAnalysisResult;
import com.rutvik.ai_code_explainer.dto.CodeAnalyzeRequest;
import com.rutvik.ai_code_explainer.dto.CodeAnalyzeResponse;
import com.rutvik.ai_code_explainer.entity.CodeSnippet;
import com.rutvik.ai_code_explainer.repository.CodeSnippetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CodeAnalysisService {

    private final CodeSnippetRepository codeSnippetRepository;
    private final GeminiClientService geminiClientService;
    private final ObjectMapper objectMapper;

    public CodeAnalyzeResponse analyze(CodeAnalyzeRequest request) {
        AIAnalysisResult analysisResult = geminiClientService.analyzeCode(
                request.getLanguage(),
                request.getCode()
        );

        CodeSnippet snippet = CodeSnippet.builder()
                .language(request.getLanguage())
                .originalCode(request.getCode())
                .explanation(analysisResult.getExplanation())
                .keyParts(toJson(safeList(analysisResult.getKeyParts())))
                .timeComplexity(analysisResult.getTimeComplexity())
                .spaceComplexity(analysisResult.getSpaceComplexity())
                .optimizedCode(analysisResult.getOptimizedCode())
                .optimizationSummary(analysisResult.getOptimizationSummary())
                .createdAt(LocalDateTime.now())
                .build();

        CodeSnippet savedSnippet = codeSnippetRepository.save(snippet);

        return mapToResponse(savedSnippet);
    }

    public List<CodeAnalyzeResponse> getRecentSnippets() {
        return codeSnippetRepository.findTop10ByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private CodeAnalyzeResponse mapToResponse(CodeSnippet snippet) {
        return CodeAnalyzeResponse.builder()
                .id(snippet.getId())
                .language(snippet.getLanguage())
                .originalCode(snippet.getOriginalCode())
                .explanation(snippet.getExplanation())
                .keyParts(fromJson(snippet.getKeyParts()))
                .timeComplexity(snippet.getTimeComplexity())
                .spaceComplexity(snippet.getSpaceComplexity())
                .optimizedCode(snippet.getOptimizedCode())
                .optimizationSummary(snippet.getOptimizationSummary())
                .createdAt(snippet.getCreatedAt())
                .build();
    }

    private List<String> safeList(List<String> values) {
        if (values == null) {
            return List.of();
        }

        return values;
    }

    private String toJson(List<String> values) {
        try {
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException ex) {
            return "[]";
        }
    }

    private List<String> fromJson(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }

        try {
            return objectMapper.readValue(value, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException ex) {
            return List.of(value);
        }
    }
}