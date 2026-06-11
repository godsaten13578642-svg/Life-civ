package com.lifeciv.model;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public final class Religion {
    private final String name;
    private final UUID founder;
    private double donations;
    private int influence;
    private final Set<UUID> followers = new LinkedHashSet<>();
    private final Set<String> holySites = new LinkedHashSet<>();

    public Religion(String name, UUID founder) {
        this.name = name;
        this.founder = founder;
        followers.add(founder);
    }

    public String name() { return name; }
    public UUID founder() { return founder; }
    public double donations() { return donations; }
    public void addDonation(double amount) { donations = Math.max(0, donations + amount); }
    public int influence() { return influence; }
    public void addInfluence(int amount) { influence = Math.max(0, influence + amount); }
    public Set<UUID> followers() { return followers; }
    public Set<String> holySites() { return holySites; }
}
