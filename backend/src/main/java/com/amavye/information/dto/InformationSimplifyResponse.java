package com.amavye.information.dto;

public class InformationSimplifyResponse {

    private String medicationName;
    private String sourceName;
    private String sourceUrl;
    private String simplifiedContent;
    private String message;

    public InformationSimplifyResponse(
            String medicationName,
            String sourceName,
            String sourceUrl,
            String simplifiedContent,
            String message
    ) {
        this.medicationName = medicationName;
        this.sourceName = sourceName;
        this.sourceUrl = sourceUrl;
        this.simplifiedContent = simplifiedContent;
        this.message = message;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public String getSourceName() {
        return sourceName;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public String getSimplifiedContent() {
        return simplifiedContent;
    }

    public String getMessage() {
        return message;
    }
}