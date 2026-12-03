package com.ps07.solar.lead.model;

public enum LeadStage {
    NEW("New"),
    CONTACTED("Contacted"),
    QUALIFIED("Qualified"),
    PROPOSAL("Proposal"),
    WON("Won"),
    LOST("Lost");

    private final String label;

    LeadStage(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
