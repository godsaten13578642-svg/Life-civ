package com.lifeciv.model;

import java.util.UUID;

public record City(String name, String nation, UUID mayor, double treasury, int developmentRating) {
    public City withTreasury(double newTreasury) {
        return new City(name, nation, mayor, Math.max(0, newTreasury), developmentRating);
    }

    public City withDevelopmentRating(int newRating) {
        return new City(name, nation, mayor, treasury, Math.max(0, Math.min(100, newRating)));
    }
}
