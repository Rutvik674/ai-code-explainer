package com.rutvik.ai_code_explainer.dto;

import com.rutvik.ai_code_explainer.enums.CodeLanguage;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class CodeAnalyzeResponse {

    private Long id;
    private CodeLanguage language;
    private String originalCode;
    private String explanation;
    private List<String> keyParts;
    private String timeComplexity;
    private String spaceComplexity;
    private String optimizedCode;
    private String optimizationSummary;
    private LocalDateTime createdAt;
}