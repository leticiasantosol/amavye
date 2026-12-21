package com.amavye.information.service;

import com.amavye.information.dto.InformationSourceResponse;
import com.amavye.information.dto.InformationSimplifyRequest;
import com.amavye.information.dto.InformationSimplifyResponse;
import org.springframework.stereotype.Service;

@Service
public class InformationService {

    private static final String ANVISA_BULARIO_URL =
            "https://consultas.anvisa.gov.br/#/bulario/";

    private final GeminiService geminiService;

    public InformationService(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public InformationSourceResponse findSource(String medicationName) {

        if (medicationName == null || medicationName.isBlank()) {
            throw new IllegalArgumentException(
                    "Informe o nome do medicamento."
            );
        }

        return new InformationSourceResponse(
                medicationName.trim(),
                "ANVISA - Bulário Eletrônico",
                ANVISA_BULARIO_URL,
                "Consulte a bula do paciente no Bulário Eletrônico da ANVISA. "
                        + "Pesquise pelo nome do medicamento."
        );
    }

    public InformationSimplifyResponse simplify(
            InformationSimplifyRequest request
    ) {

        if (request.getMedicationName() == null
                || request.getMedicationName().isBlank()
                || request.getContent() == null
                || request.getContent().isBlank()) {
            throw new IllegalArgumentException(
                    "Informe o medicamento e o texto da bula."
            );
        }

        String simplifiedContent;
        String message;

        try {
            simplifiedContent = geminiService.simplify(
                    request.getContent()
            );

            if (simplifiedContent == null || simplifiedContent.isBlank()) {
                throw new IllegalStateException(
                        "A IA não retornou conteúdo."
                );
            }

            message = "Texto simplificado com auxílio de IA. "
                    + "Consulte a bula original para conferir as orientações.";

        } catch (RuntimeException exception) {
            simplifiedContent = request.getContent();
            message = "Não foi possível simplificar o texto agora. "
                    + "Exibimos o conteúdo original para consulta.";
        }

        return new InformationSimplifyResponse(
                request.getMedicationName().trim(),
                "ANVISA - Bulário Eletrônico",
                ANVISA_BULARIO_URL,
                simplifiedContent,
                message
        );
    }
}
