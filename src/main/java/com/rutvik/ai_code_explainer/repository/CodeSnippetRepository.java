package com.rutvik.ai_code_explainer.repository;

import com.rutvik.ai_code_explainer.entity.CodeSnippet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CodeSnippetRepository extends JpaRepository<CodeSnippet, Long> {

    List<CodeSnippet> findTop10ByOrderByCreatedAtDesc();
}