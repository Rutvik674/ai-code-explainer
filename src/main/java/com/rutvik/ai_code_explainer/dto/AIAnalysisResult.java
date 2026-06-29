package com.rutvik.ai_code_explainer.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AIAnalysisResult {

    private String explanation;
    private List<String> keyParts;
    private String timeComplexity;
    private String spaceComplexity;
    private String optimizedCode;
    private String optimizationSummary;
}