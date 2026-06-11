package com.lifeciv.command;

import com.lifeciv.LifeCivPlugin;
import com.lifeciv.model.Business;
import com.lifeciv.model.GovernmentType;
import com.lifeciv.model.HistoryEvent;
import com.lifeciv.model.Nation;
import com.lifeciv.model.PlayerProfile;
import com.lifeciv.model.WorkType;
import com.lifeciv.util.Text;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class CivCommand implements CommandExecutor, TabCompleter {
    private static final DateTimeFormatter HISTORY_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());
    private final LifeCivPlugin plugin;

    public CivCommand(LifeCivPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return gui(sender);
        }
        if (args[0].equalsIgnoreCase("help")) {
            help(sender);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("gui") || sub.equals("menu")) return gui(sender);
        if (sub.equals("profile")) return profile(sender);
        if (sub.equals("work")) return work(sender, args);
        if (sub.equals("nation")) return nation(sender, args);
        if (sub.equals("city")) return city(sender, args);
        if (sub.equals("business")) return business(sender, args);
        if (sub.equals("religion")) return religion(sender, args);
        if (sub.equals("history")) return history(sender);
        if (sub.equals("event")) return event(sender, args);
        if (sub.equals("admin")) return admin(sender, args);
        sender.sendMessage(Text.color("&cUnknown LifeCiv command. Use &e/civ help&c."));
        return true;
    }

    private void help(CommandSender sender) {
        sender.sendMessage(Text.color("&6&lLifeCiv Commands"));
        sender.sendMessage(Text.color("&e/civ gui &7- Open the LifeCiv inventory menu."));
        sender.sendMessage(Text.color("&e/civ profile &7- View your identity, wealth class, traits, reputation, and influence."));
        sender.sendMessage(Text.color("&e/civ work set <job> &7- Choose your job role."));
        sender.sendMessage(Text.color("&e/civ nation create <name> <government> &7- Found a nation."));
        sender.sendMessage(Text.color("&e/civ nation info <name> &7- Inspect a nation."));
        sender.sendMessage(Text.color("&e/civ city create <name> <nation> &7- Create a city for a nation."));
        sender.sendMessage(Text.color("&e/civ business create <name> <industry> &7- Start a company."));
        sender.sendMessage(Text.color("&e/civ religion create <name> &7- Found a religion."));
        sender.sendMessage(Text.color("&e/civ history &7- View the world timeline."));
        sender.sendMessage(Text.color("&e/civ event <category> <message> &7- Log an event. Admins can use this for booms, wars, plagues, elections."));
        if (sender.hasPermission("lifeciv.admin")) {
            sender.sendMessage(Text.color("&c/civ admin money|influence|jail|release|crime|save ..."));
        }
    }

    private boolean gui(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            help(sender);
            return true;
        }
        plugin.gui().openMain(player);
        return true;
    }

    private boolean profile(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have LifeCiv profiles.");
            return true;
        }
        PlayerProfile profile = plugin.profiles().profile(player);
        sender.sendMessage(Text.color("&6&l" + player.getName() + "'s Civilization Profile"));
        sender.sendMessage(Text.color("&7Wealth: &e" + Text.money(profile.money(), plugin.currencyName()) + " &8(" + plugin.profiles().wealthRank(profile, plugin.getConfig()) + ")"));
        sender.sendMessage(Text.color("&7Occupation: &b" + profile.occupationClass().label() + " &8| &7Work: &b" + profile.workType().label() + " &8(" + profile.workType().category() + ")"));
        sender.sendMessage(Text.color("&7Influence: &d" + profile.influence() + " &8| &7Reputation: &a" + profile.reputation() + " &8| &7Crimes: &c" + profile.crimes()));
        sender.sendMessage(Text.color("&7Appearance: &f" + profile.appearanceTrait().label()));
        sender.sendMessage(Text.color("&7Traits: &f" + Text.join(profile.traits().stream().map(trait -> trait.label() + " (&7" + trait.category() + "&f)").toList())));
        return true;
    }

    private boolean work(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can set work.");
            return true;
        }
        if (args.length < 3 || !args[1].equalsIgnoreCase("set")) {
            sender.sendMessage(Text.color("&cUse /civ work set <job>."));
            return true;
        }
        String requested = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        WorkType.parse(requested).ifPresentOrElse(type -> {
            PlayerProfile profile = plugin.profiles().profile(player);
            profile.workType(type);
            plugin.history().record("Work", player.getName() + " became a " + type.label() + ".");
            sender.sendMessage(Text.color("&aYour work type is now &e" + type.label() + "&a."));
        }, () -> sender.sendMessage(Text.color("&cUnknown job. Try Miner, Farmer, Police, Judge, Politician, Journalist, Religious Leader, etc.")));
        return true;
    }

    private boolean nation(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Text.color("&cUse /civ nation create <name> <government> or /civ nation info <name>."));
            return true;
        }
        if (args[1].equalsIgnoreCase("create")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can found nations.");
                return true;
            }
            if (args.length < 4) {
                sender.sendMessage(Text.color("&cUse /civ nation create <name> <government>."));
                return true;
            }
            String name = args[2];
            GovernmentType government = GovernmentType.parse(args[3]);
            if (!plugin.world().createNation(name, player.getUniqueId(), government)) {
                sender.sendMessage(Text.color("&cThat nation already exists."));
                return true;
            }
            plugin.history().record("Nation", player.getName() + " founded " + name + " as a " + government.label() + ".");
            Bukkit.broadcastMessage(Text.color("&6[Nation] &e" + name + " &7has been founded as a &b" + government.label() + "&7."));
            return true;
        }
        if (args[1].equalsIgnoreCase("info") && args.length >= 3) {
            plugin.world().nation(args[2]).ifPresentOrElse(nation -> showNation(sender, nation), () -> sender.sendMessage(Text.color("&cNation not found.")));
            return true;
        }
        sender.sendMessage(Text.color("&cUnknown nation command."));
        return true;
    }

    private void showNation(CommandSender sender, Nation nation) {
        sender.sendMessage(Text.color("&6&lNation: " + nation.name()));
        sender.sendMessage(Text.color("&7Government: &b" + nation.governmentType().label() + " &8| &7Capital: &e" + nation.capitalCity()));
        sender.sendMessage(Text.color("&7Treasury: &6" + Text.money(nation.treasury(), plugin.currencyName()) + " &8| &7Military: &c" + nation.military() + " &8| &7Population: &a" + nation.citizens().size()));
        sender.sendMessage(Text.color("&7Flag: &f" + nation.flag()));
        sender.sendMessage(Text.color("&7Laws: &f" + Text.join(nation.laws())));
    }

    private boolean city(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can create cities.");
            return true;
        }
        if (args.length < 4 || !args[1].equalsIgnoreCase("create")) {
            sender.sendMessage(Text.color("&cUse /civ city create <name> <nation>."));
            return true;
        }
        if (plugin.world().createCity(args[2], args[3], player.getUniqueId())) {
            plugin.history().record("City", player.getName() + " founded the city of " + args[2] + " in " + args[3] + ".");
            sender.sendMessage(Text.color("&aCity created."));
        } else {
            sender.sendMessage(Text.color("&cCity exists or nation was not found."));
        }
        return true;
    }

    private boolean business(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can create businesses.");
            return true;
        }
        if (args.length < 4 || !args[1].equalsIgnoreCase("create")) {
            sender.sendMessage(Text.color("&cUse /civ business create <name> <industry>."));
            return true;
        }
        if (plugin.world().createBusiness(args[2], args[3], player.getUniqueId())) {
            PlayerProfile profile = plugin.profiles().profile(player);
            profile.addInfluence(10);
            plugin.history().record("Business", player.getName() + " launched " + args[2] + " in the " + args[3] + " industry.");
            sender.sendMessage(Text.color("&aBusiness created. You gained &d10 influence&a."));
        } else {
            sender.sendMessage(Text.color("&cThat business already exists."));
        }
        return true;
    }

    private boolean religion(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can found religions.");
            return true;
        }
        if (args.length < 3 || !args[1].equalsIgnoreCase("create")) {
            sender.sendMessage(Text.color("&cUse /civ religion create <name>."));
            return true;
        }
        if (plugin.world().createReligion(args[2], player.getUniqueId())) {
            plugin.profiles().profile(player).addInfluence(25);
            plugin.history().record("Religion", player.getName() + " founded the religion of " + args[2] + ".");
            sender.sendMessage(Text.color("&aReligion founded. You gained &d25 influence&a."));
        } else {
            sender.sendMessage(Text.color("&cThat religion already exists."));
        }
        return true;
    }

    private boolean history(CommandSender sender) {
        sender.sendMessage(Text.color("&6&lWorld History"));
        for (HistoryEvent event : plugin.history().latest(10)) {
            sender.sendMessage(Text.color("&8[" + HISTORY_TIME.format(event.timestamp()) + "] &e" + event.category() + "&7: " + event.message()));
        }
        return true;
    }

    private boolean event(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(Text.color("&cUse /civ event <category> <message>."));
            return true;
        }
        String category = args[1];
        String message = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        plugin.history().record(category, message);
        Bukkit.broadcastMessage(Text.color("&6[World Event] &e" + category + "&7: " + message));
        return true;
    }

    private boolean admin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("lifeciv.admin")) {
            sender.sendMessage(Text.color("&cYou do not have permission."));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(Text.color("&cUse /civ admin money|influence|jail|release|crime|save ..."));
            return true;
        }
        if (args[1].equalsIgnoreCase("save")) {
            plugin.saveData();
            sender.sendMessage(Text.color("&aLifeCiv data saved."));
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage(Text.color("&cUse /civ admin <money|influence|jail|release|crime> <player> [amount/minutes/reason]."));
            return true;
        }
        String action = args[1].toLowerCase(Locale.ROOT);
        if (!action.equals("release") && args.length < 4) {
            sender.sendMessage(Text.color("&cUse /civ admin " + action + " <player> <amount/minutes/reason>."));
            return true;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);
        Player online = target.getPlayer();
        if (online == null) {
            sender.sendMessage(Text.color("&cTarget must be online for profile admin actions in this foundation version."));
            return true;
        }
        PlayerProfile profile = plugin.profiles().profile(online);
        switch (action) {
            case "money" -> {
                Double amount = parseDouble(sender, args[3], "money amount");
                if (amount == null) {
                    return true;
                }
                profile.addMoney(amount);
                plugin.history().record("Admin", sender.getName() + " adjusted " + online.getName() + "'s money by " + amount + ".");
                sender.sendMessage(Text.color("&aMoney adjusted."));
            }
            case "influence" -> {
                Long amount = parseLong(sender, args[3], "influence amount");
                if (amount == null) {
                    return true;
                }
                profile.addInfluence(amount);
                plugin.history().record("Admin", sender.getName() + " adjusted " + online.getName() + "'s influence by " + amount + ".");
                sender.sendMessage(Text.color("&aInfluence adjusted."));
            }
            case "jail" -> {
                Long minutes = parseLong(sender, args[3], "jail minutes");
                if (minutes == null) {
                    return true;
                }
                profile.jailedUntilEpochMillis(System.currentTimeMillis() + minutes * 60_000L);
                profile.addCrime();
                plugin.history().record("Crime", online.getName() + " was jailed for " + minutes + " minutes.");
                sender.sendMessage(Text.color("&aPlayer jailed."));
            }
            case "release" -> {
                profile.jailedUntilEpochMillis(0);
                plugin.history().record("Court", online.getName() + " was released from jail by " + sender.getName() + ".");
                sender.sendMessage(Text.color("&aPlayer released."));
            }
            case "crime" -> {
                String reason = String.join(" ", Arrays.copyOfRange(args, 3, args.length));
                profile.addCrime();
                plugin.history().record("Crime", online.getName() + " received a criminal record entry: " + reason + ".");
                sender.sendMessage(Text.color("&aCrime recorded."));
            }
            default -> sender.sendMessage(Text.color("&cUnknown admin action."));
        }
        return true;
    }

    private Double parseDouble(CommandSender sender, String value, String label) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException exception) {
            sender.sendMessage(Text.color("&cInvalid " + label + ": &e" + value));
            return null;
        }
    }

    private Long parseLong(CommandSender sender, String value, String label) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            sender.sendMessage(Text.color("&cInvalid " + label + ": &e" + value));
            return null;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("help", "gui", "menu", "profile", "work", "nation", "city", "business", "religion", "history", "event", "admin"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("nation")) {
            return filter(List.of("create", "info"), args[1]);
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("nation") && args[1].equalsIgnoreCase("create")) {
            return filter(Arrays.stream(GovernmentType.values()).map(GovernmentType::label).toList(), args[3]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("admin")) {
            return filter(List.of("money", "influence", "jail", "release", "crime", "save"), args[1]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("work") && args[1].equalsIgnoreCase("set")) {
            return filter(Arrays.stream(WorkType.values()).map(WorkType::label).toList(), args[2]);
        }
        return List.of();
    }

    private List<String> filter(List<String> options, String token) {
        String lower = token.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                matches.add(option);
            }
        }
        return matches;
    }
}
