package com.amavye.information.dto;

public class InformationSourceResponse {

    private String medicationName;
    private String sourceName;
    private String sourceUrl;
    private String message;

    public InformationSourceResponse(
            String medicationName,
            String sourceName,
            String sourceUrl,
            String message
    ) {
        this.medicationName = medicationName;
        this.sourceName = sourceName;
        this.sourceUrl = sourceUrl;
        this.message = message;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public void setMedicationName(String medicationName) {
        this.medicationName = medicationName;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
