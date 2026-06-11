package com.lifeciv;

import com.lifeciv.command.CivCommand;
import com.lifeciv.gui.CivGui;
import com.lifeciv.gui.CivGuiListener;
import com.lifeciv.listener.PlayerLifecycleListener;
import com.lifeciv.service.HistoryService;
import com.lifeciv.service.ProfileService;
import com.lifeciv.service.WorldService;
import java.io.File;
import java.io.IOException;
import java.util.Objects;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class LifeCivPlugin extends JavaPlugin {
    private ProfileService profileService;
    private WorldService worldService;
    private HistoryService historyService;
    private CivGui civGui;
    private File dataFile;
    private FileConfiguration data;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        dataFile = new File(getDataFolder(), "data.yml");
        data = YamlConfiguration.loadConfiguration(dataFile);
        profileService = new ProfileService(getConfig().getDouble("starting-money", 25), getConfig().getLong("starting-influence", 0));
        worldService = new WorldService();
        historyService = new HistoryService();
        civGui = new CivGui(this);
        loadData();
        CivCommand civCommand = new CivCommand(this);
        Objects.requireNonNull(getCommand("civ"), "civ command missing from plugin.yml").setExecutor(civCommand);
        Objects.requireNonNull(getCommand("civ"), "civ command missing from plugin.yml").setTabCompleter(civCommand);
        getServer().getPluginManager().registerEvents(new PlayerLifecycleListener(this), this);
        getServer().getPluginManager().registerEvents(new CivGuiListener(civGui), this);
        long interval = Math.max(1, getConfig().getLong("auto-save-minutes", 5)) * 60L * 20L;
        getServer().getScheduler().runTaskTimer(this, this::saveData, interval, interval);
        historyService.record("Server", "LifeCiv systems enabled for a new civilization age.");
    }

    @Override
    public void onDisable() {
        saveData();
    }

    public ProfileService profiles() { return profileService; }
    public WorldService world() { return worldService; }
    public HistoryService history() { return historyService; }
    public CivGui gui() { return civGui; }
    public String currencyName() { return getConfig().getString("currency-name", "Gold"); }

    public void loadData() {
        profileService.load(data);
        worldService.load(data);
        historyService.load(data);
    }

    public void saveData() {
        profileService.save(data);
        worldService.save(data);
        historyService.save(data);
        try {
            data.save(dataFile);
        } catch (IOException exception) {
            getLogger().severe("Could not save LifeCiv data.yml: " + exception.getMessage());
        }
    }
}
