package com.amavye.information.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final Client client;
    private final String model;

    public GeminiService(
            @Value("${gemini.api-key}") String apiKey,
            @Value("${gemini.model}") String model
    ) {
        this.model = model;
        this.client = Client.builder()
                .apiKey(apiKey)
                .build();
    }

    public String simplify(String content) {

        GenerateContentResponse response = client.models.generateContent(
                model,
                "Simplifique o texto abaixo em português brasileiro, "
                        + "usando linguagem clara e acessível. "
                        + "Não acrescente informações, não recomende doses "
                        + "e não altere orientações médicas.\n\n"
                        + content,
                null
        );

        return response.text();
    }
}
