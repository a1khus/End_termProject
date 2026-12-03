package com.ps07.solar.lead.service;

public class LeadSubmissionException extends RuntimeException {

    private final String field;

    public LeadSubmissionException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
