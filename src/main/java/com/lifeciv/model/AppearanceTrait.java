package com.lifeciv.model;

public enum AppearanceTrait {
    BEAUTIFUL_HANDSOME("Beautiful / Handsome", 8),
    CUTE("Cute", 5),
    MEH("Meh", 0),
    BAD_LOOKING("Bad Looking", -4),
    UGLY("Ugly", -8);

    private final String label;
    private final int reputationModifier;

    AppearanceTrait(String label, int reputationModifier) {
        this.label = label;
        this.reputationModifier = reputationModifier;
    }

    public String label() {
        return label;
    }

    public int reputationModifier() {
        return reputationModifier;
    }
}
