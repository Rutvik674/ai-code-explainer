package com.rutvik.ai_code_explainer;

import com.rutvik.ai_code_explainer.config.GeminiProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(GeminiProperties.class)
public class AiCodeExplainerApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiCodeExplainerApplication.class, args);
	}
}