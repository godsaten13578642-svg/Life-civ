package com.lifeciv.model;

public enum OccupationClass {
    UNEMPLOYED("Unemployed"),
    OFF_GRID("Off Grid"),
    CRIME_LIFE("Crime Life"),
    EMPLOYED("Employed"),
    FREELANCER("Freelancer"),
    OWNER("Owner");

    private final String label;

    OccupationClass(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static OccupationClass parse(String value) {
        for (OccupationClass occupation : values()) {
            if (occupation.name().equalsIgnoreCase(value) || occupation.label.equalsIgnoreCase(value)) {
                return occupation;
            }
        }
        return UNEMPLOYED;
    }
}
