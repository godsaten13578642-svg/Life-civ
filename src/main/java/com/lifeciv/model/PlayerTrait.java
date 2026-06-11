package com.lifeciv.model;

public enum PlayerTrait {
    BORN_POOR("Born Poor", "Wealth"),
    BORN_MIDDLE_CLASS("Born Middle Class", "Wealth"),
    BORN_RICH("Born Rich", "Wealth"),
    BLESSED("Blessed", "Divine"),
    CURSED("Cursed", "Divine"),
    HOLY("Holy", "Divine"),
    DEMONIC("Demonic", "Divine"),
    TALENTED("Talented", "Talent"),
    UNTALENTED("Untalented", "Talent"),
    GENIUS("Genius", "Talent"),
    PRODIGY("Prodigy", "Talent"),
    CHARISMATIC("Charismatic", "Social"),
    ANTISOCIAL("Antisocial", "Social"),
    NOBLE_BLOOD("Noble Blood", "Social"),
    COMMON_BLOOD("Common Blood", "Social"),
    HARD_WORKER("Hard Worker", "Economic"),
    ENTREPRENEUR("Entrepreneur", "Economic"),
    FRUGAL("Frugal", "Economic"),
    GAMBLER("Gambler", "Economic"),
    LUCKY("Lucky", "Special"),
    UNLUCKY("Unlucky", "Special"),
    CHOSEN_ONE("Chosen One", "Special");

    private final String label;
    private final String category;

    PlayerTrait(String label, String category) {
        this.label = label;
        this.category = category;
    }

    public String label() {
        return label;
    }

    public String category() {
        return category;
    }
}
