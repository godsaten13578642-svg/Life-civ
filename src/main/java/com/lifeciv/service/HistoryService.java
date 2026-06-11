package com.lifeciv.service;

import com.lifeciv.model.HistoryEvent;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

public final class HistoryService {
    private final List<HistoryEvent> events = new ArrayList<>();

    public void record(String category, String message) {
        events.add(new HistoryEvent(Instant.now(), category, message));
        if (events.size() > 500) {
            events.removeFirst();
        }
    }

    public List<HistoryEvent> latest(int count) {
        int start = Math.max(0, events.size() - count);
        List<HistoryEvent> latest = new ArrayList<>(events.subList(start, events.size()));
        Collections.reverse(latest);
        return latest;
    }

    public void load(FileConfiguration data) {
        events.clear();
        ConfigurationSection section = data.getConfigurationSection("history");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection event = section.getConfigurationSection(key);
            if (event != null) {
                events.add(new HistoryEvent(Instant.parse(event.getString("time", Instant.now().toString())), event.getString("category", "World"), event.getString("message", "Unknown event")));
            }
        }
    }

    public void save(FileConfiguration data) {
        data.set("history", null);
        int index = 0;
        for (HistoryEvent event : events) {
            String path = "history." + index++;
            data.set(path + ".time", event.timestamp().toString());
            data.set(path + ".category", event.category());
            data.set(path + ".message", event.message());
        }
    }
}
