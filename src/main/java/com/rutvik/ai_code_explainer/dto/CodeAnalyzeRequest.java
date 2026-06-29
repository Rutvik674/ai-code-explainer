package com.rutvik.ai_code_explainer.dto;

import com.rutvik.ai_code_explainer.enums.CodeLanguage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CodeAnalyzeRequest {

    @NotNull(message = "Language is required")
    private CodeLanguage language;

    @NotBlank(message = "Code snippet cannot be empty")
    private String code;
}