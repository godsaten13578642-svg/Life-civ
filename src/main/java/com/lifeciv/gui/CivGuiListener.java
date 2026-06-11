package com.lifeciv.gui;

import com.lifeciv.util.Text;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

public final class CivGuiListener implements Listener {
    private final CivGui gui;

    public CivGuiListener(CivGui gui) {
        this.gui = gui;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory topInventory = event.getView().getTopInventory();
        if (!(topInventory.getHolder() instanceof CivGuiHolder holder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getRawSlot() < 0 || event.getRawSlot() >= topInventory.getSize()) {
            return;
        }
        if (holder.menuType() == CivGuiHolder.MenuType.MAIN) {
            handleMainClick(player, event.getRawSlot());
            return;
        }
        handleWorkClick(player, holder, event.getRawSlot());
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof CivGuiHolder) {
            event.setCancelled(true);
        }
    }

    private void handleMainClick(Player player, int slot) {
        switch (slot) {
            case 10 -> {
                player.closeInventory();
                player.performCommand("civ profile");
            }
            case 11 -> gui.openWork(player);
            case 12 -> {
                player.closeInventory();
                player.sendMessage(Text.color("&eNation commands: &f/civ nation create <name> <government>&7, &f/civ nation info <name>&7, &f/civ city create <name> <nation>"));
            }
            case 13 -> {
                player.closeInventory();
                player.sendMessage(Text.color("&eBusiness commands: &f/civ business create <name> <industry>"));
            }
            case 14 -> {
                player.closeInventory();
                player.sendMessage(Text.color("&eReligion commands: &f/civ religion create <name>"));
            }
            case 15 -> {
                player.closeInventory();
                player.performCommand("civ history");
            }
            case 16 -> {
                player.closeInventory();
                player.performCommand("civ help");
            }
            case 21 -> {
                player.closeInventory();
                player.performCommand("civ economy work");
            }
            case 22 -> {
                player.closeInventory();
                player.performCommand("civ economy tax");
            }
            case 23 -> {
                player.closeInventory();
                player.sendMessage(Text.color("&eBounty command: &f/civ bounty <player> <amount>"));
            }
            default -> {
            }
        }
    }

    private void handleWorkClick(Player player, CivGuiHolder holder, int slot) {
        if (slot == 53) {
            gui.openMain(player);
            return;
        }
        if (holder.workType(slot) != null) {
            gui.chooseWork(player, holder.workType(slot));
        }
    }
}
