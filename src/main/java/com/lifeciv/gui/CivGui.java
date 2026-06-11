package com.lifeciv.gui;

import com.lifeciv.LifeCivPlugin;
import com.lifeciv.model.OccupationClass;
import com.lifeciv.model.PlayerProfile;
import com.lifeciv.model.WorkType;
import com.lifeciv.util.Text;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class CivGui {
    public static final int MAIN_SIZE = 27;
    public static final int WORK_SIZE = 54;

    private final LifeCivPlugin plugin;

    public CivGui(LifeCivPlugin plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        PlayerProfile profile = plugin.profiles().profile(player);
        CivGuiHolder holder = new CivGuiHolder(CivGuiHolder.MenuType.MAIN);
        Inventory inventory = Bukkit.createInventory(holder, MAIN_SIZE, Text.color("&6&lLifeCiv Menu"));
        holder.inventory(inventory);

        inventory.setItem(10, item(Material.PLAYER_HEAD, "&eYour Profile",
            "&7Wealth: &f" + plugin.profiles().wealthRank(profile, plugin.getConfig()),
            "&7Money: &6" + Text.money(profile.money(), plugin.currencyName()),
            "&7Influence: &d" + profile.influence(),
            "&8Click to print your full profile."));
        inventory.setItem(11, item(Material.IRON_PICKAXE, "&bChoose Work",
            "&7Current: &f" + profile.workType().label(),
            "&7Category: &f" + profile.workType().category(),
            "&8Click to open the job board."));
        inventory.setItem(12, item(Material.OAK_SIGN, "&aNations & Cities",
            "&7Nations: &f" + plugin.world().nations().size(),
            "&7Cities: &f" + plugin.world().cities().size(),
            "&8Click for nation command help."));
        inventory.setItem(13, item(Material.EMERALD, "&2Businesses",
            "&7Businesses: &f" + plugin.world().businesses().size(),
            "&7Build companies, hire workers, and grow influence.",
            "&8Click for business command help."));
        inventory.setItem(14, item(Material.ENCHANTED_BOOK, "&dReligions",
            "&7Religions: &f" + plugin.world().religions().size(),
            "&7Found faiths, gather followers, and earn influence.",
            "&8Click for religion command help."));
        inventory.setItem(15, item(Material.CLOCK, "&6World History",
            "&7See the latest wars, elections, business launches,",
            "&7religions, admin events, and world events.",
            "&8Click to print history."));
        inventory.setItem(16, item(player.hasPermission("lifeciv.admin") ? Material.COMMAND_BLOCK : Material.BOOK, player.hasPermission("lifeciv.admin") ? "&cAdmin Tools" : "&fHelp",
            player.hasPermission("lifeciv.admin") ? "&7Economy, jail, crime, and save tools." : "&7View all LifeCiv commands.",
            player.hasPermission("lifeciv.admin") ? "&8Click for admin command help." : "&8Click to print help."));
        inventory.setItem(21, item(Material.GOLD_INGOT, "&6Work & Earn",
            "&7Use your selected job to earn gold and influence.",
            "&8Click to run /civ economy work."));
        inventory.setItem(22, item(Material.SUNFLOWER, "&ePay National Taxes",
            "&7Fund your nation's treasury and gain reputation.",
            "&8Click to run /civ economy tax."));
        inventory.setItem(23, item(Material.REDSTONE, "&cBounties",
            "&7Players can place bounties on criminals and rivals.",
            "&8Click for bounty command help."));

        player.openInventory(inventory);
    }

    public void openWork(Player player) {
        CivGuiHolder holder = new CivGuiHolder(CivGuiHolder.MenuType.WORK);
        Inventory inventory = Bukkit.createInventory(holder, WORK_SIZE, Text.color("&9&lLifeCiv Job Board"));
        holder.inventory(inventory);

        List<WorkType> jobs = Arrays.stream(WorkType.values())
            .filter(workType -> workType != WorkType.NONE)
            .toList();
        int slot = 0;
        for (WorkType workType : jobs) {
            if (slot >= WORK_SIZE - 1) {
                break;
            }
            holder.workSlot(slot, workType);
            inventory.setItem(slot, item(materialFor(workType), "&e" + workType.label(),
                "&7Category: &f" + workType.category(),
                "&8Click to choose this job."));
            slot++;
        }
        inventory.setItem(53, item(Material.BARRIER, "&cBack", "&7Return to the main LifeCiv menu."));
        player.openInventory(inventory);
    }

    public void chooseWork(Player player, WorkType workType) {
        PlayerProfile profile = plugin.profiles().profile(player);
        profile.workType(workType);
        profile.occupationClass(occupationFor(workType));
        plugin.history().record("Work", player.getName() + " became a " + workType.label() + ".");
        player.closeInventory();
        player.sendMessage(Text.color("&aYour work type is now &e" + workType.label() + "&a."));
    }

    private OccupationClass occupationFor(WorkType workType) {
        return switch (workType.category()) {
            case "Government Work", "Community Work" -> OccupationClass.EMPLOYED;
            case "Influence Work", "Work" -> OccupationClass.FREELANCER;
            default -> OccupationClass.UNEMPLOYED;
        };
    }

    private ItemStack item(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(Text.color(name));
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                coloredLore.add(Text.color(line));
            }
            meta.setLore(coloredLore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private Material materialFor(WorkType workType) {
        return switch (workType) {
            case MINER -> Material.DIAMOND_PICKAXE;
            case FARMER -> Material.WHEAT;
            case BUILDER -> Material.BRICKS;
            case LUMBERJACK -> Material.IRON_AXE;
            case FISHERMAN -> Material.FISHING_ROD;
            case BLACKSMITH -> Material.ANVIL;
            case DOCTOR -> Material.GOLDEN_APPLE;
            case TEACHER -> Material.WRITABLE_BOOK;
            case FIREFIGHTER -> Material.WATER_BUCKET;
            case EVENT_HOST -> Material.FIREWORK_ROCKET;
            case POLICE -> Material.SHIELD;
            case SOLDIER -> Material.IRON_SWORD;
            case JUDGE -> Material.IRON_INGOT;
            case MAYOR -> Material.BELL;
            case GOVERNOR -> Material.MAP;
            case POLITICIAN -> Material.PAPER;
            case DIPLOMAT -> Material.NAME_TAG;
            case JOURNALIST -> Material.LECTERN;
            case RELIGIOUS_LEADER -> Material.ENCHANTED_BOOK;
            case NONE -> Material.BARRIER;
        };
    }
}
