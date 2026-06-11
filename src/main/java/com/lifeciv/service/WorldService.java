package com.lifeciv.service;

import com.lifeciv.model.Business;
import com.lifeciv.model.City;
import com.lifeciv.model.GovernmentType;
import com.lifeciv.model.Nation;
import com.lifeciv.model.Religion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

public final class WorldService {
    private final Map<String, Nation> nations = new HashMap<>();
    private final Map<String, City> cities = new HashMap<>();
    private final Map<String, Business> businesses = new HashMap<>();
    private final Map<String, Religion> religions = new HashMap<>();

    public boolean createNation(String name, UUID founder, GovernmentType type) {
        String key = key(name);
        if (nations.containsKey(key)) {
            return false;
        }
        nations.put(key, new Nation(name, founder, founder, type));
        return true;
    }

    public boolean createCity(String name, String nation, UUID mayor) {
        String key = key(name);
        if (cities.containsKey(key) || !nations.containsKey(key(nation))) {
            return false;
        }
        cities.put(key, new City(name, nation, mayor, 0, 1));
        nations.get(key(nation)).capitalCity(name);
        return true;
    }

    public boolean createBusiness(String name, String industry, UUID owner) {
        String key = key(name);
        if (businesses.containsKey(key)) {
            return false;
        }
        businesses.put(key, new Business(name, industry, owner));
        return true;
    }

    public boolean createReligion(String name, UUID founder) {
        String key = key(name);
        if (religions.containsKey(key)) {
            return false;
        }
        religions.put(key, new Religion(name, founder));
        return true;
    }

    public Optional<Nation> nation(String name) { return Optional.ofNullable(nations.get(key(name))); }
    public Optional<City> city(String name) { return Optional.ofNullable(cities.get(key(name))); }
    public Optional<Business> business(String name) { return Optional.ofNullable(businesses.get(key(name))); }
    public Optional<Religion> religion(String name) { return Optional.ofNullable(religions.get(key(name))); }
    public Optional<Nation> nationFor(UUID playerId) {
        return nations.values().stream().filter(nation -> nation.citizens().contains(playerId)).findFirst();
    }
    public Optional<Religion> religionFor(UUID playerId) {
        return religions.values().stream().filter(religion -> religion.followers().contains(playerId)).findFirst();
    }
    public List<Nation> nations() { return new ArrayList<>(nations.values()); }
    public List<City> cities() { return new ArrayList<>(cities.values()); }
    public List<Business> businesses() { return new ArrayList<>(businesses.values()); }
    public List<Religion> religions() { return new ArrayList<>(religions.values()); }

    private String key(String name) {
        return name.toLowerCase(Locale.ROOT).replace(' ', '_');
    }

    public void load(FileConfiguration data) {
        nations.clear();
        cities.clear();
        businesses.clear();
        religions.clear();
        loadNations(data.getConfigurationSection("nations"));
        loadCities(data.getConfigurationSection("cities"));
        loadBusinesses(data.getConfigurationSection("businesses"));
        loadReligions(data.getConfigurationSection("religions"));
    }

    private void loadNations(ConfigurationSection section) {
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection item = section.getConfigurationSection(key);
            if (item == null) {
                continue;
            }
            Nation nation = new Nation(item.getString("name", key), UUID.fromString(item.getString("founder")), UUID.fromString(item.getString("leader")), GovernmentType.parse(item.getString("government", "DEMOCRACY")));
            nation.flag(item.getString("flag", "White Banner"));
            nation.capitalCity(item.getString("capital", "Unset"));
            nation.addTreasury(item.getDouble("treasury"));
            nation.taxRate(item.getDouble("tax-rate", 0.05));
            nation.addMilitary(item.getInt("military"));
            item.getStringList("citizens").forEach(value -> nation.citizens().add(UUID.fromString(value)));
            nation.laws().addAll(item.getStringList("laws"));
            nation.allies().addAll(item.getStringList("allies"));
            nations.put(key(nation.name()), nation);
        }
    }

    private void loadCities(ConfigurationSection section) {
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection item = section.getConfigurationSection(key);
            if (item != null) {
                cities.put(key(item.getString("name", key)), new City(item.getString("name", key), item.getString("nation", "Unknown"), UUID.fromString(item.getString("mayor")), item.getDouble("treasury"), item.getInt("development")));
            }
        }
    }

    private void loadBusinesses(ConfigurationSection section) {
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection item = section.getConfigurationSection(key);
            if (item == null) {
                continue;
            }
            Business business = new Business(item.getString("name", key), item.getString("industry", "Shop"), UUID.fromString(item.getString("owner")));
            business.addBalance(item.getDouble("balance"));
            business.salary(item.getDouble("salary", 20));
            business.level(item.getInt("level", 1));
            business.sharesIssued(item.getInt("shares", 100));
            item.getStringList("employees").forEach(value -> business.employees().add(UUID.fromString(value)));
            businesses.put(key(business.name()), business);
        }
    }

    private void loadReligions(ConfigurationSection section) {
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection item = section.getConfigurationSection(key);
            if (item == null) {
                continue;
            }
            Religion religion = new Religion(item.getString("name", key), UUID.fromString(item.getString("founder")));
            religion.addDonation(item.getDouble("donations"));
            religion.addInfluence(item.getInt("influence"));
            item.getStringList("followers").forEach(value -> religion.followers().add(UUID.fromString(value)));
            religion.holySites().addAll(item.getStringList("holy-sites"));
            religions.put(key(religion.name()), religion);
        }
    }

    public void save(FileConfiguration data) {
        data.set("nations", null);
        data.set("cities", null);
        data.set("businesses", null);
        data.set("religions", null);
        nations.values().forEach(nation -> {
            String path = "nations." + key(nation.name());
            data.set(path + ".name", nation.name());
            data.set(path + ".founder", nation.founder().toString());
            data.set(path + ".leader", nation.leader().toString());
            data.set(path + ".flag", nation.flag());
            data.set(path + ".capital", nation.capitalCity());
            data.set(path + ".treasury", nation.treasury());
            data.set(path + ".tax-rate", nation.taxRate());
            data.set(path + ".government", nation.governmentType().name());
            data.set(path + ".military", nation.military());
            data.set(path + ".citizens", nation.citizens().stream().map(UUID::toString).toList());
            data.set(path + ".laws", new ArrayList<>(nation.laws()));
            data.set(path + ".allies", new ArrayList<>(nation.allies()));
        });
        cities.values().forEach(city -> {
            String path = "cities." + key(city.name());
            data.set(path + ".name", city.name());
            data.set(path + ".nation", city.nation());
            data.set(path + ".mayor", city.mayor().toString());
            data.set(path + ".treasury", city.treasury());
            data.set(path + ".development", city.developmentRating());
        });
        businesses.values().forEach(business -> {
            String path = "businesses." + key(business.name());
            data.set(path + ".name", business.name());
            data.set(path + ".industry", business.industry());
            data.set(path + ".owner", business.owner().toString());
            data.set(path + ".balance", business.balance());
            data.set(path + ".salary", business.salary());
            data.set(path + ".level", business.level());
            data.set(path + ".shares", business.sharesIssued());
            data.set(path + ".employees", business.employees().stream().map(UUID::toString).toList());
        });
        religions.values().forEach(religion -> {
            String path = "religions." + key(religion.name());
            data.set(path + ".name", religion.name());
            data.set(path + ".founder", religion.founder().toString());
            data.set(path + ".donations", religion.donations());
            data.set(path + ".influence", religion.influence());
            data.set(path + ".followers", religion.followers().stream().map(UUID::toString).toList());
            data.set(path + ".holy-sites", new ArrayList<>(religion.holySites()));
        });
    }
}
