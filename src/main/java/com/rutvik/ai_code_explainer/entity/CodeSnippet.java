package com.rutvik.ai_code_explainer.entity;

import com.rutvik.ai_code_explainer.enums.CodeLanguage;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodeSnippet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CodeLanguage language;

    @Lob
    @Column(nullable = false)
    private String originalCode;

    @Lob
    @Column(nullable = false)
    private String explanation;

    @Lob
    private String keyParts;

    private String timeComplexity;

    private String spaceComplexity;

    @Lob
    private String optimizedCode;

    @Lob
    private String optimizationSummary;

    private LocalDateTime createdAt;
}