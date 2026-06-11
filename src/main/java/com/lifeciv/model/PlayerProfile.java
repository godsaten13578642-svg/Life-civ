package com.lifeciv.model;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public final class PlayerProfile {
    private final UUID uuid;
    private String name;
    private double money;
    private long influence;
    private OccupationClass occupationClass;
    private WorkType workType;
    private final Set<PlayerTrait> traits;
    private AppearanceTrait appearanceTrait;
    private int reputation;
    private int crimes;
    private long jailedUntilEpochMillis;

    public PlayerProfile(UUID uuid, String name, double money, long influence, OccupationClass occupationClass,
                         WorkType workType, Set<PlayerTrait> traits, AppearanceTrait appearanceTrait,
                         int reputation, int crimes, long jailedUntilEpochMillis) {
        this.uuid = uuid;
        this.name = name;
        this.money = money;
        this.influence = influence;
        this.occupationClass = occupationClass;
        this.workType = workType;
        this.traits = EnumSet.copyOf(traits);
        this.appearanceTrait = appearanceTrait;
        this.reputation = reputation;
        this.crimes = crimes;
        this.jailedUntilEpochMillis = jailedUntilEpochMillis;
    }

    public UUID uuid() { return uuid; }
    public String name() { return name; }
    public void name(String name) { this.name = name; }
    public double money() { return money; }
    public void addMoney(double amount) { this.money = Math.max(0, money + amount); }
    public long influence() { return influence; }
    public void addInfluence(long amount) { this.influence = Math.max(0, influence + amount); }
    public OccupationClass occupationClass() { return occupationClass; }
    public void occupationClass(OccupationClass occupationClass) { this.occupationClass = occupationClass; }
    public WorkType workType() { return workType; }
    public void workType(WorkType workType) { this.workType = workType; }
    public Set<PlayerTrait> traits() { return traits; }
    public AppearanceTrait appearanceTrait() { return appearanceTrait; }
    public int reputation() { return reputation + appearanceTrait.reputationModifier(); }
    public void addReputation(int amount) { this.reputation += amount; }
    public int crimes() { return crimes; }
    public void addCrime() { crimes++; }
    public long jailedUntilEpochMillis() { return jailedUntilEpochMillis; }
    public void jailedUntilEpochMillis(long jailedUntilEpochMillis) { this.jailedUntilEpochMillis = jailedUntilEpochMillis; }
    public boolean jailed() { return System.currentTimeMillis() < jailedUntilEpochMillis; }
}
