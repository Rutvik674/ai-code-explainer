package com.rutvik.ai_code_explainer.controller;

import com.rutvik.ai_code_explainer.dto.CodeAnalyzeRequest;
import com.rutvik.ai_code_explainer.dto.CodeAnalyzeResponse;
import com.rutvik.ai_code_explainer.service.CodeAnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/snippets")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class CodeExplainerController {

    private final CodeAnalysisService codeAnalysisService;

    @PostMapping("/analyze")
    public CodeAnalyzeResponse analyzeCode(@Valid @RequestBody CodeAnalyzeRequest request) {
        return codeAnalysisService.analyze(request);
    }

    @GetMapping
    public List<CodeAnalyzeResponse> getRecentSnippets() {
        return codeAnalysisService.getRecentSnippets();
    }
}