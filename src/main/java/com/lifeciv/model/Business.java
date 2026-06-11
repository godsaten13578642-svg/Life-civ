package com.lifeciv.model;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public final class Business {
    private final String name;
    private final String industry;
    private final UUID owner;
    private double balance;
    private int sharesIssued;
    private final Set<UUID> employees = new LinkedHashSet<>();

    public Business(String name, String industry, UUID owner) {
        this.name = name;
        this.industry = industry;
        this.owner = owner;
        this.sharesIssued = 100;
    }

    public String name() { return name; }
    public String industry() { return industry; }
    public UUID owner() { return owner; }
    public double balance() { return balance; }
    public void addBalance(double amount) { balance = Math.max(0, balance + amount); }
    public int sharesIssued() { return sharesIssued; }
    public void sharesIssued(int sharesIssued) { this.sharesIssued = Math.max(1, sharesIssued); }
    public Set<UUID> employees() { return employees; }
}
