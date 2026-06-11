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
    private double bounty;
    private String nationName;
    private String religionName;
    private long jailedUntilEpochMillis;
    private long lastWorkEpochMillis;

    public PlayerProfile(UUID uuid, String name, double money, long influence, OccupationClass occupationClass,
                         WorkType workType, Set<PlayerTrait> traits, AppearanceTrait appearanceTrait,
                         int reputation, int crimes, long jailedUntilEpochMillis) {
        this(uuid, name, money, influence, occupationClass, workType, traits, appearanceTrait, reputation, crimes, 0, "", "", jailedUntilEpochMillis, 0);
    }

    public PlayerProfile(UUID uuid, String name, double money, long influence, OccupationClass occupationClass,
                         WorkType workType, Set<PlayerTrait> traits, AppearanceTrait appearanceTrait,
                         int reputation, int crimes, double bounty, String nationName, String religionName,
                         long jailedUntilEpochMillis, long lastWorkEpochMillis) {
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
        this.bounty = bounty;
        this.nationName = nationName;
        this.religionName = religionName;
        this.jailedUntilEpochMillis = jailedUntilEpochMillis;
        this.lastWorkEpochMillis = lastWorkEpochMillis;
    }

    public UUID uuid() { return uuid; }
    public String name() { return name; }
    public void name(String name) { this.name = name; }
    public double money() { return money; }
    public void addMoney(double amount) { this.money = Math.max(0, money + amount); }
    public boolean withdraw(double amount) {
        if (amount <= 0 || money < amount) {
            return false;
        }
        money -= amount;
        return true;
    }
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
    public double bounty() { return bounty; }
    public void addBounty(double amount) { bounty = Math.max(0, bounty + amount); }
    public void clearBounty() { bounty = 0; }
    public String nationName() { return nationName; }
    public void nationName(String nationName) { this.nationName = nationName == null ? "" : nationName; }
    public String religionName() { return religionName; }
    public void religionName(String religionName) { this.religionName = religionName == null ? "" : religionName; }
    public long jailedUntilEpochMillis() { return jailedUntilEpochMillis; }
    public void jailedUntilEpochMillis(long jailedUntilEpochMillis) { this.jailedUntilEpochMillis = jailedUntilEpochMillis; }
    public boolean jailed() { return System.currentTimeMillis() < jailedUntilEpochMillis; }
    public long lastWorkEpochMillis() { return lastWorkEpochMillis; }
    public void lastWorkEpochMillis(long lastWorkEpochMillis) { this.lastWorkEpochMillis = lastWorkEpochMillis; }
}
