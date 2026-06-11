package com.lifeciv.model;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public final class Nation {
    private final String name;
    private final UUID founder;
    private UUID leader;
    private String flag;
    private String capitalCity;
    private double treasury;
    private double taxRate;
    private GovernmentType governmentType;
    private int military;
    private final Set<UUID> citizens = new LinkedHashSet<>();
    private final Set<String> laws = new LinkedHashSet<>();
    private final Set<String> allies = new LinkedHashSet<>();

    public Nation(String name, UUID founder, UUID leader, GovernmentType governmentType) {
        this.name = name;
        this.founder = founder;
        this.leader = leader;
        this.governmentType = governmentType;
        this.flag = "White Banner";
        this.capitalCity = "Unset";
        this.taxRate = 0.05;
        citizens.add(founder);
    }

    public String name() { return name; }
    public UUID founder() { return founder; }
    public UUID leader() { return leader; }
    public void leader(UUID leader) { this.leader = leader; }
    public String flag() { return flag; }
    public void flag(String flag) { this.flag = flag; }
    public String capitalCity() { return capitalCity; }
    public void capitalCity(String capitalCity) { this.capitalCity = capitalCity; }
    public double treasury() { return treasury; }
    public void addTreasury(double amount) { treasury = Math.max(0, treasury + amount); }
    public double taxRate() { return taxRate; }
    public void taxRate(double taxRate) { this.taxRate = Math.max(0, Math.min(0.5, taxRate)); }
    public GovernmentType governmentType() { return governmentType; }
    public void governmentType(GovernmentType governmentType) { this.governmentType = governmentType; }
    public int military() { return military; }
    public void addMilitary(int amount) { military = Math.max(0, military + amount); }
    public Set<UUID> citizens() { return citizens; }
    public Set<String> laws() { return laws; }
    public Set<String> allies() { return allies; }
}
