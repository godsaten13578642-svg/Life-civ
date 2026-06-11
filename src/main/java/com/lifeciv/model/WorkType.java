package com.lifeciv.model;

import java.util.Arrays;
import java.util.Optional;

public enum WorkType {
    NONE("None", "None"),
    MINER("Miner", "Work"),
    FARMER("Farmer", "Work"),
    BUILDER("Builder", "Work"),
    LUMBERJACK("Lumberjack", "Work"),
    FISHERMAN("Fisherman", "Work"),
    BLACKSMITH("Blacksmith", "Work"),
    DOCTOR("Doctor", "Community Work"),
    TEACHER("Teacher", "Community Work"),
    FIREFIGHTER("Firefighter", "Community Work"),
    EVENT_HOST("Event Host", "Community Work"),
    POLICE("Police", "Government Work"),
    SOLDIER("Soldier", "Government Work"),
    JUDGE("Judge", "Government Work"),
    MAYOR("Mayor", "Government Work"),
    GOVERNOR("Governor", "Government Work"),
    POLITICIAN("Politician", "Influence Work"),
    DIPLOMAT("Diplomat", "Influence Work"),
    JOURNALIST("Journalist", "Influence Work"),
    RELIGIOUS_LEADER("Religious Leader", "Influence Work");

    private final String label;
    private final String category;

    WorkType(String label, String category) {
        this.label = label;
        this.category = category;
    }

    public String label() {
        return label;
    }

    public String category() {
        return category;
    }

    public static Optional<WorkType> parse(String value) {
        String normalized = value.replace('-', '_').replace(' ', '_');
        return Arrays.stream(values())
            .filter(type -> type.name().equalsIgnoreCase(normalized) || type.label.equalsIgnoreCase(value))
            .findFirst();
    }
}
