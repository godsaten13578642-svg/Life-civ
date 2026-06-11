package com.lifeciv.model;

public enum GovernmentType {
    KINGDOM("Kingdom"),
    REPUBLIC("Republic"),
    DEMOCRACY("Democracy"),
    DICTATORSHIP("Dictatorship"),
    THEOCRACY("Theocracy"),
    ANARCHY("Anarchy");

    private final String label;

    GovernmentType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static GovernmentType parse(String value) {
        for (GovernmentType type : values()) {
            if (type.name().equalsIgnoreCase(value) || type.label.equalsIgnoreCase(value)) {
                return type;
            }
        }
        return DEMOCRACY;
    }
}
