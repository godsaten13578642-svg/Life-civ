package com.lifeciv.service;

import com.lifeciv.model.AppearanceTrait;
import com.lifeciv.model.OccupationClass;
import com.lifeciv.model.PlayerProfile;
import com.lifeciv.model.PlayerTrait;
import com.lifeciv.model.WorkType;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public final class ProfileService {
    private final Map<UUID, PlayerProfile> profiles = new HashMap<>();
    private final Random random = new Random();
    private double startingMoney;
    private long startingInfluence;

    public ProfileService(double startingMoney, long startingInfluence) {
        this.startingMoney = startingMoney;
        this.startingInfluence = startingInfluence;
    }

    public PlayerProfile profile(Player player) {
        return profiles.computeIfAbsent(player.getUniqueId(), uuid -> create(player));
    }

    public PlayerProfile byId(UUID uuid) {
        return profiles.get(uuid);
    }

    public String wealthRank(PlayerProfile profile, FileConfiguration config) {
        String best = "Slave";
        ConfigurationSection ranks = config.getConfigurationSection("wealth-ranks");
        if (ranks == null) {
            return best;
        }
        for (String rank : ranks.getKeys(false)) {
            if (profile.money() >= ranks.getDouble(rank)) {
                best = rank;
            }
        }
        return best;
    }

    private PlayerProfile create(Player player) {
        Set<PlayerTrait> traits = EnumSet.noneOf(PlayerTrait.class);
        traits.add(rollWealthTrait());
        traits.add(randomFrom(PlayerTrait.BLESSED, PlayerTrait.CURSED, PlayerTrait.HOLY, PlayerTrait.DEMONIC));
        traits.add(randomFrom(PlayerTrait.TALENTED, PlayerTrait.UNTALENTED, PlayerTrait.GENIUS, PlayerTrait.PRODIGY));
        traits.add(randomFrom(PlayerTrait.CHARISMATIC, PlayerTrait.ANTISOCIAL, PlayerTrait.NOBLE_BLOOD, PlayerTrait.COMMON_BLOOD));
        traits.add(randomFrom(PlayerTrait.HARD_WORKER, PlayerTrait.ENTREPRENEUR, PlayerTrait.FRUGAL, PlayerTrait.GAMBLER));
        if (random.nextDouble() < 0.15) {
            traits.add(randomFrom(PlayerTrait.LUCKY, PlayerTrait.UNLUCKY, PlayerTrait.CHOSEN_ONE));
        }
        AppearanceTrait appearance = randomFrom(AppearanceTrait.values());
        double money = startingMoney;
        if (traits.contains(PlayerTrait.BORN_RICH)) {
            money *= 8;
        } else if (traits.contains(PlayerTrait.BORN_MIDDLE_CLASS)) {
            money *= 3;
        }
        return new PlayerProfile(player.getUniqueId(), player.getName(), money, startingInfluence, OccupationClass.UNEMPLOYED, WorkType.NONE, traits, appearance, 0, 0, 0);
    }

    private PlayerTrait rollWealthTrait() {
        double value = random.nextDouble();
        if (value < 0.12) {
            return PlayerTrait.BORN_RICH;
        }
        if (value < 0.45) {
            return PlayerTrait.BORN_MIDDLE_CLASS;
        }
        return PlayerTrait.BORN_POOR;
    }

    @SafeVarargs
    private <T> T randomFrom(T... values) {
        return values[random.nextInt(values.length)];
    }

    public void load(FileConfiguration data) {
        profiles.clear();
        ConfigurationSection section = data.getConfigurationSection("players");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection player = section.getConfigurationSection(key);
            if (player == null) {
                continue;
            }
            UUID uuid = UUID.fromString(key);
            Set<PlayerTrait> traits = EnumSet.noneOf(PlayerTrait.class);
            for (String trait : player.getStringList("traits")) {
                traits.add(PlayerTrait.valueOf(trait));
            }
            if (traits.isEmpty()) {
                traits.add(PlayerTrait.BORN_POOR);
            }
            profiles.put(uuid, new PlayerProfile(uuid,
                player.getString("name", "Unknown"),
                player.getDouble("money"),
                player.getLong("influence"),
                OccupationClass.parse(player.getString("occupation", "UNEMPLOYED")),
                WorkType.parse(player.getString("work", "NONE")).orElse(WorkType.NONE),
                traits,
                AppearanceTrait.valueOf(player.getString("appearance", "MEH")),
                player.getInt("reputation"),
                player.getInt("crimes"),
                player.getDouble("bounty"),
                player.getString("nation", ""),
                player.getString("religion", ""),
                player.getLong("jailed-until"),
                player.getLong("last-work")));
        }
    }

    public void save(FileConfiguration data) {
        data.set("players", null);
        for (PlayerProfile profile : profiles.values()) {
            String path = "players." + profile.uuid();
            data.set(path + ".name", profile.name());
            data.set(path + ".money", profile.money());
            data.set(path + ".influence", profile.influence());
            data.set(path + ".occupation", profile.occupationClass().name());
            data.set(path + ".work", profile.workType().name());
            data.set(path + ".traits", profile.traits().stream().map(Enum::name).toList());
            data.set(path + ".appearance", profile.appearanceTrait().name());
            data.set(path + ".reputation", profile.reputation() - profile.appearanceTrait().reputationModifier());
            data.set(path + ".crimes", profile.crimes());
            data.set(path + ".bounty", profile.bounty());
            data.set(path + ".nation", profile.nationName());
            data.set(path + ".religion", profile.religionName());
            data.set(path + ".jailed-until", profile.jailedUntilEpochMillis());
            data.set(path + ".last-work", profile.lastWorkEpochMillis());
        }
    }

    public List<PlayerProfile> profiles() {
        return new ArrayList<>(profiles.values());
    }
}
