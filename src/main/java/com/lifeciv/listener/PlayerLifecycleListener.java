package com.lifeciv.listener;

import com.lifeciv.LifeCivPlugin;
import com.lifeciv.model.PlayerProfile;
import com.lifeciv.util.Text;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public final class PlayerLifecycleListener implements Listener {
    private final LifeCivPlugin plugin;

    public PlayerLifecycleListener(LifeCivPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        PlayerProfile profile = plugin.profiles().profile(event.getPlayer());
        profile.name(event.getPlayer().getName());
        event.getPlayer().sendMessage(Text.color("&6Welcome to LifeCiv.&7 Wealth: &e" + plugin.profiles().wealthRank(profile, plugin.getConfig()) + "&7 | Influence: &b" + profile.influence()));
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        PlayerProfile profile = plugin.profiles().profile(event.getPlayer());
        if (!profile.jailed()) {
            return;
        }
        if (event.getFrom().getBlockX() != event.getTo().getBlockX() || event.getFrom().getBlockZ() != event.getTo().getBlockZ()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Text.color("&cYou are jailed and cannot leave until your sentence expires."));
        }
    }
}
