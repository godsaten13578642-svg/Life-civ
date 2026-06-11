package com.lifeciv.command;

import com.lifeciv.LifeCivPlugin;
import com.lifeciv.model.Business;
import com.lifeciv.model.GovernmentType;
import com.lifeciv.model.HistoryEvent;
import com.lifeciv.model.Nation;
import com.lifeciv.model.OccupationClass;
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
        if (sub.equals("economy") || sub.equals("eco")) return economy(sender, args);
        if (sub.equals("bounty")) return bounty(sender, args);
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
        sender.sendMessage(Text.color("&e/civ economy work|pay|tax &7- Earn gold, pay players, and pay national taxes."));
        sender.sendMessage(Text.color("&e/civ bounty <player> <amount> &7- Put a bounty on a criminal or rival."));
        sender.sendMessage(Text.color("&e/civ nation create|join|leave|deposit|law|tax|info &7- Manage nations."));
        sender.sendMessage(Text.color("&e/civ city create <name> <nation> &7- Create a city for a nation."));
        sender.sendMessage(Text.color("&e/civ business create|info|deposit|work|salary|upgrade &7- Grow companies."));
        sender.sendMessage(Text.color("&e/civ religion create|join|info|donate|holy-site &7- Build religions."));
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
        sender.sendMessage(Text.color("&7Nation: &b" + emptyLabel(profile.nationName()) + " &8| &7Religion: &d" + emptyLabel(profile.religionName()) + " &8| &7Bounty: &c" + Text.money(profile.bounty(), plugin.currencyName())));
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
            profile.occupationClass(occupationFor(type));
            plugin.history().record("Work", player.getName() + " became a " + type.label() + ".");
            sender.sendMessage(Text.color("&aYour work type is now &e" + type.label() + "&a."));
        }, () -> sender.sendMessage(Text.color("&cUnknown job. Try Miner, Farmer, Police, Judge, Politician, Journalist, Religious Leader, etc.")));
        return true;
    }


    private boolean economy(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use the economy.");
            return true;
        }
        PlayerProfile profile = plugin.profiles().profile(player);
        if (args.length < 2) {
            sender.sendMessage(Text.color("&cUse /civ economy work, /civ economy pay <player> <amount>, or /civ economy tax."));
            return true;
        }
        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "work" -> {
                long now = System.currentTimeMillis();
                long cooldownMillis = Math.max(5, plugin.getConfig().getLong("work-cooldown-seconds", 300)) * 1000L;
                long remaining = profile.lastWorkEpochMillis() + cooldownMillis - now;
                if (remaining > 0) {
                    sender.sendMessage(Text.color("&cYou can work again in &e" + ((remaining + 999) / 1000) + " seconds&c."));
                    return true;
                }
                double pay = workPay(profile);
                profile.addMoney(pay);
                profile.addInfluence(1);
                profile.lastWorkEpochMillis(now);
                plugin.world().nationFor(player.getUniqueId()).ifPresent(nation -> {
                    double tax = pay * nation.taxRate();
                    if (profile.withdraw(tax)) {
                        nation.addTreasury(tax);
                    }
                });
                plugin.history().record("Economy", player.getName() + " earned " + Text.money(pay, plugin.currencyName()) + " as a " + profile.workType().label() + ".");
                sender.sendMessage(Text.color("&aYou worked as a &e" + profile.workType().label() + "&a and earned &6" + Text.money(pay, plugin.currencyName()) + "&a."));
            }
            case "pay" -> {
                if (args.length < 4) {
                    sender.sendMessage(Text.color("&cUse /civ economy pay <player> <amount>."));
                    return true;
                }
                Player target = Bukkit.getPlayer(args[2]);
                if (target == null) {
                    sender.sendMessage(Text.color("&cThat player must be online."));
                    return true;
                }
                Double amount = parsePositiveDouble(sender, args[3], "payment amount");
                if (amount == null) {
                    return true;
                }
                if (!profile.withdraw(amount)) {
                    sender.sendMessage(Text.color("&cYou do not have enough " + plugin.currencyName() + "."));
                    return true;
                }
                plugin.profiles().profile(target).addMoney(amount);
                plugin.history().record("Economy", player.getName() + " paid " + target.getName() + " " + Text.money(amount, plugin.currencyName()) + ".");
                sender.sendMessage(Text.color("&aPayment sent."));
                target.sendMessage(Text.color("&aYou received &6" + Text.money(amount, plugin.currencyName()) + " &afrom &e" + player.getName() + "&a."));
            }
            case "tax" -> {
                plugin.world().nationFor(player.getUniqueId()).ifPresentOrElse(nation -> {
                    double tax = Math.max(1, profile.money() * nation.taxRate());
                    if (!profile.withdraw(tax)) {
                        sender.sendMessage(Text.color("&cYou do not have enough money to pay taxes."));
                        return;
                    }
                    nation.addTreasury(tax);
                    profile.addReputation(1);
                    plugin.history().record("Taxes", player.getName() + " paid " + Text.money(tax, plugin.currencyName()) + " to " + nation.name() + ".");
                    sender.sendMessage(Text.color("&aPaid &6" + Text.money(tax, plugin.currencyName()) + " &ato &e" + nation.name() + "&a."));
                }, () -> sender.sendMessage(Text.color("&cJoin a nation before paying taxes.")));
            }
            default -> sender.sendMessage(Text.color("&cUnknown economy action."));
        }
        return true;
    }

    private boolean bounty(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can place bounties.");
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage(Text.color("&cUse /civ bounty <player> <amount>."));
            return true;
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(Text.color("&cThat player must be online."));
            return true;
        }
        Double amount = parsePositiveDouble(sender, args[2], "bounty amount");
        if (amount == null) {
            return true;
        }
        PlayerProfile profile = plugin.profiles().profile(player);
        if (!profile.withdraw(amount)) {
            sender.sendMessage(Text.color("&cYou do not have enough " + plugin.currencyName() + "."));
            return true;
        }
        PlayerProfile targetProfile = plugin.profiles().profile(target);
        targetProfile.addBounty(amount);
        targetProfile.addReputation(-2);
        plugin.history().record("Crime", player.getName() + " placed a " + Text.money(amount, plugin.currencyName()) + " bounty on " + target.getName() + ".");
        Bukkit.broadcastMessage(Text.color("&c[Bounty] &e" + target.getName() + " &7now has a bounty of &6" + Text.money(targetProfile.bounty(), plugin.currencyName()) + "&7."));
        return true;
    }

    private boolean nation(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Text.color("&cUse /civ nation create|join|leave|deposit|law|tax|info."));
            return true;
        }
        String action = args[1].toLowerCase(Locale.ROOT);
        if (action.equals("info") && args.length >= 3) {
            plugin.world().nation(args[2]).ifPresentOrElse(nation -> showNation(sender, nation), () -> sender.sendMessage(Text.color("&cNation not found.")));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use nation actions.");
            return true;
        }
        PlayerProfile profile = plugin.profiles().profile(player);
        switch (action) {
            case "create" -> {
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
                profile.nationName(name);
                profile.addInfluence(25);
                plugin.history().record("Nation", player.getName() + " founded " + name + " as a " + government.label() + ".");
                Bukkit.broadcastMessage(Text.color("&6[Nation] &e" + name + " &7has been founded as a &b" + government.label() + "&7."));
            }
            case "join" -> {
                if (args.length < 3) {
                    sender.sendMessage(Text.color("&cUse /civ nation join <name>."));
                    return true;
                }
                plugin.world().nation(args[2]).ifPresentOrElse(nation -> {
                    plugin.world().nationFor(player.getUniqueId()).ifPresent(oldNation -> oldNation.citizens().remove(player.getUniqueId()));
                    nation.citizens().add(player.getUniqueId());
                    profile.nationName(nation.name());
                    profile.addInfluence(3);
                    plugin.history().record("Nation", player.getName() + " joined " + nation.name() + ".");
                    sender.sendMessage(Text.color("&aYou joined &e" + nation.name() + "&a."));
                }, () -> sender.sendMessage(Text.color("&cNation not found.")));
            }
            case "leave" -> {
                plugin.world().nationFor(player.getUniqueId()).ifPresentOrElse(nation -> {
                    if (nation.leader().equals(player.getUniqueId())) {
                        sender.sendMessage(Text.color("&cLeaders cannot leave until leadership is transferred by an admin/future election system."));
                        return;
                    }
                    nation.citizens().remove(player.getUniqueId());
                    profile.nationName("");
                    plugin.history().record("Nation", player.getName() + " left " + nation.name() + ".");
                    sender.sendMessage(Text.color("&aYou left &e" + nation.name() + "&a."));
                }, () -> sender.sendMessage(Text.color("&cYou are not in a nation.")));
            }
            case "deposit" -> {
                if (args.length < 3) {
                    sender.sendMessage(Text.color("&cUse /civ nation deposit <amount>."));
                    return true;
                }
                Double amount = parsePositiveDouble(sender, args[2], "deposit amount");
                if (amount == null) {
                    return true;
                }
                plugin.world().nationFor(player.getUniqueId()).ifPresentOrElse(nation -> {
                    if (!profile.withdraw(amount)) {
                        sender.sendMessage(Text.color("&cYou do not have enough " + plugin.currencyName() + "."));
                        return;
                    }
                    nation.addTreasury(amount);
                    profile.addInfluence(2);
                    plugin.history().record("Nation", player.getName() + " donated " + Text.money(amount, plugin.currencyName()) + " to " + nation.name() + ".");
                    sender.sendMessage(Text.color("&aDeposited &6" + Text.money(amount, plugin.currencyName()) + " &ainto &e" + nation.name() + "&a."));
                }, () -> sender.sendMessage(Text.color("&cJoin a nation first.")));
            }
            case "law" -> {
                if (args.length < 3) {
                    sender.sendMessage(Text.color("&cUse /civ nation law <law text>."));
                    return true;
                }
                plugin.world().nationFor(player.getUniqueId()).ifPresentOrElse(nation -> {
                    if (!nation.leader().equals(player.getUniqueId())) {
                        sender.sendMessage(Text.color("&cOnly the nation leader can add laws."));
                        return;
                    }
                    String law = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                    nation.laws().add(law);
                    plugin.history().record("Law", nation.name() + " passed a law: " + law);
                    sender.sendMessage(Text.color("&aLaw added."));
                }, () -> sender.sendMessage(Text.color("&cJoin or create a nation first.")));
            }
            case "tax" -> {
                if (args.length < 3) {
                    sender.sendMessage(Text.color("&cUse /civ nation tax <0-50 percent>."));
                    return true;
                }
                Double percent = parseDouble(sender, args[2], "tax percent");
                if (percent == null) {
                    return true;
                }
                if (percent < 0 || percent > 50) {
                    sender.sendMessage(Text.color("&cTax percent must be between 0 and 50."));
                    return true;
                }
                plugin.world().nationFor(player.getUniqueId()).ifPresentOrElse(nation -> {
                    if (!nation.leader().equals(player.getUniqueId())) {
                        sender.sendMessage(Text.color("&cOnly the nation leader can set taxes."));
                        return;
                    }
                    nation.taxRate(percent / 100.0);
                    plugin.history().record("Taxes", nation.name() + " changed tax rate to " + percent + "%.");
                    sender.sendMessage(Text.color("&aTax rate set to &e" + Math.round(nation.taxRate() * 100) + "%&a."));
                }, () -> sender.sendMessage(Text.color("&cJoin or create a nation first.")));
            }
            default -> sender.sendMessage(Text.color("&cUnknown nation command."));
        }
        return true;
    }

    private void showNation(CommandSender sender, Nation nation) {
        sender.sendMessage(Text.color("&6&lNation: " + nation.name()));
        sender.sendMessage(Text.color("&7Government: &b" + nation.governmentType().label() + " &8| &7Capital: &e" + nation.capitalCity()));
        sender.sendMessage(Text.color("&7Treasury: &6" + Text.money(nation.treasury(), plugin.currencyName()) + " &8| &7Military: &c" + nation.military() + " &8| &7Population: &a" + nation.citizens().size()));
        sender.sendMessage(Text.color("&7Tax Rate: &e" + Math.round(nation.taxRate() * 100) + "% &8| &7Flag: &f" + nation.flag()));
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
        if (args.length < 2) {
            sender.sendMessage(Text.color("&cUse /civ business create|info|deposit|work|salary|upgrade."));
            return true;
        }
        if (args[1].equalsIgnoreCase("info") && args.length >= 3) {
            plugin.world().business(args[2]).ifPresentOrElse(business -> showBusiness(sender, business), () -> sender.sendMessage(Text.color("&cBusiness not found.")));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use business actions.");
            return true;
        }
        PlayerProfile profile = plugin.profiles().profile(player);
        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "create" -> {
                if (args.length < 4) {
                    sender.sendMessage(Text.color("&cUse /civ business create <name> <industry>."));
                    return true;
                }
                if (plugin.world().createBusiness(args[2], args[3], player.getUniqueId())) {
                    profile.occupationClass(OccupationClass.OWNER);
                    profile.addInfluence(10);
                    plugin.history().record("Business", player.getName() + " launched " + args[2] + " in the " + args[3] + " industry.");
                    sender.sendMessage(Text.color("&aBusiness created. You gained &d10 influence&a."));
                } else {
                    sender.sendMessage(Text.color("&cThat business already exists."));
                }
            }
            case "deposit" -> {
                if (args.length < 4) {
                    sender.sendMessage(Text.color("&cUse /civ business deposit <name> <amount>."));
                    return true;
                }
                Double amount = parsePositiveDouble(sender, args[3], "deposit amount");
                if (amount == null) {
                    return true;
                }
                plugin.world().business(args[2]).ifPresentOrElse(business -> {
                    if (!business.owner().equals(player.getUniqueId())) {
                        sender.sendMessage(Text.color("&cOnly the owner can fund this business."));
                        return;
                    }
                    if (!profile.withdraw(amount)) {
                        sender.sendMessage(Text.color("&cYou do not have enough " + plugin.currencyName() + "."));
                        return;
                    }
                    business.addBalance(amount);
                    sender.sendMessage(Text.color("&aBusiness funded with &6" + Text.money(amount, plugin.currencyName()) + "&a."));
                }, () -> sender.sendMessage(Text.color("&cBusiness not found.")));
            }
            case "work" -> {
                if (args.length < 3) {
                    sender.sendMessage(Text.color("&cUse /civ business work <name>."));
                    return true;
                }
                plugin.world().business(args[2]).ifPresentOrElse(business -> {
                    business.employees().add(player.getUniqueId());
                    if (!business.withdraw(business.salary())) {
                        sender.sendMessage(Text.color("&cThat business cannot afford payroll right now."));
                        return;
                    }
                    profile.addMoney(business.salary());
                    profile.occupationClass(OccupationClass.EMPLOYED);
                    profile.addInfluence(1);
                    business.addBalance(business.level() * 3.0);
                    plugin.history().record("Business", player.getName() + " worked for " + business.name() + ".");
                    sender.sendMessage(Text.color("&aYou worked for &e" + business.name() + " &aand earned &6" + Text.money(business.salary(), plugin.currencyName()) + "&a."));
                }, () -> sender.sendMessage(Text.color("&cBusiness not found.")));
            }
            case "salary" -> {
                if (args.length < 4) {
                    sender.sendMessage(Text.color("&cUse /civ business salary <name> <amount>."));
                    return true;
                }
                Double salary = parsePositiveDouble(sender, args[3], "salary");
                if (salary == null) {
                    return true;
                }
                plugin.world().business(args[2]).ifPresentOrElse(business -> {
                    if (!business.owner().equals(player.getUniqueId())) {
                        sender.sendMessage(Text.color("&cOnly the owner can set salary."));
                        return;
                    }
                    business.salary(salary);
                    sender.sendMessage(Text.color("&aSalary set to &6" + Text.money(salary, plugin.currencyName()) + "&a."));
                }, () -> sender.sendMessage(Text.color("&cBusiness not found.")));
            }
            case "upgrade" -> {
                if (args.length < 3) {
                    sender.sendMessage(Text.color("&cUse /civ business upgrade <name>."));
                    return true;
                }
                plugin.world().business(args[2]).ifPresentOrElse(business -> {
                    if (!business.owner().equals(player.getUniqueId())) {
                        sender.sendMessage(Text.color("&cOnly the owner can upgrade this business."));
                        return;
                    }
                    double cost = business.level() * 250.0;
                    if (!business.withdraw(cost)) {
                        sender.sendMessage(Text.color("&cBusiness needs &6" + Text.money(cost, plugin.currencyName()) + " &cto upgrade."));
                        return;
                    }
                    business.upgrade();
                    profile.addInfluence(5);
                    plugin.history().record("Business", business.name() + " upgraded to level " + business.level() + ".");
                    sender.sendMessage(Text.color("&aBusiness upgraded to level &e" + business.level() + "&a."));
                }, () -> sender.sendMessage(Text.color("&cBusiness not found.")));
            }
            default -> sender.sendMessage(Text.color("&cUnknown business command."));
        }
        return true;
    }

    private void showBusiness(CommandSender sender, Business business) {
        sender.sendMessage(Text.color("&6&lBusiness: " + business.name()));
        sender.sendMessage(Text.color("&7Industry: &b" + business.industry() + " &8| &7Level: &e" + business.level() + " &8| &7Employees: &a" + business.employees().size()));
        sender.sendMessage(Text.color("&7Balance: &6" + Text.money(business.balance(), plugin.currencyName()) + " &8| &7Salary: &6" + Text.money(business.salary(), plugin.currencyName())));
        sender.sendMessage(Text.color("&7Shares Issued: &f" + business.sharesIssued()));
    }

    private boolean religion(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Text.color("&cUse /civ religion create|join|info|donate|holy-site."));
            return true;
        }
        if (args[1].equalsIgnoreCase("info") && args.length >= 3) {
            plugin.world().religion(args[2]).ifPresentOrElse(religion -> showReligion(sender, religion), () -> sender.sendMessage(Text.color("&cReligion not found.")));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use religion actions.");
            return true;
        }
        PlayerProfile profile = plugin.profiles().profile(player);
        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "create" -> {
                if (args.length < 3) {
                    sender.sendMessage(Text.color("&cUse /civ religion create <name>."));
                    return true;
                }
                if (plugin.world().createReligion(args[2], player.getUniqueId())) {
                    profile.religionName(args[2]);
                    profile.addInfluence(25);
                    plugin.history().record("Religion", player.getName() + " founded the religion of " + args[2] + ".");
                    sender.sendMessage(Text.color("&aReligion founded. You gained &d25 influence&a."));
                } else {
                    sender.sendMessage(Text.color("&cThat religion already exists."));
                }
            }
            case "join" -> {
                if (args.length < 3) {
                    sender.sendMessage(Text.color("&cUse /civ religion join <name>."));
                    return true;
                }
                plugin.world().religion(args[2]).ifPresentOrElse(religion -> {
                    plugin.world().religionFor(player.getUniqueId()).ifPresent(oldReligion -> oldReligion.followers().remove(player.getUniqueId()));
                    religion.followers().add(player.getUniqueId());
                    religion.addInfluence(1);
                    profile.religionName(religion.name());
                    profile.addInfluence(2);
                    plugin.history().record("Religion", player.getName() + " joined " + religion.name() + ".");
                    sender.sendMessage(Text.color("&aYou joined &d" + religion.name() + "&a."));
                }, () -> sender.sendMessage(Text.color("&cReligion not found.")));
            }
            case "donate" -> {
                if (args.length < 4) {
                    sender.sendMessage(Text.color("&cUse /civ religion donate <name> <amount>."));
                    return true;
                }
                Double amount = parsePositiveDouble(sender, args[3], "donation amount");
                if (amount == null) {
                    return true;
                }
                plugin.world().religion(args[2]).ifPresentOrElse(religion -> {
                    if (!profile.withdraw(amount)) {
                        sender.sendMessage(Text.color("&cYou do not have enough " + plugin.currencyName() + "."));
                        return;
                    }
                    religion.addDonation(amount);
                    religion.addInfluence((int) Math.max(1, amount / 25));
                    profile.addInfluence(1);
                    plugin.history().record("Religion", player.getName() + " donated " + Text.money(amount, plugin.currencyName()) + " to " + religion.name() + ".");
                    sender.sendMessage(Text.color("&aDonation sent."));
                }, () -> sender.sendMessage(Text.color("&cReligion not found.")));
            }
            case "holy-site" -> {
                if (args.length < 4) {
                    sender.sendMessage(Text.color("&cUse /civ religion holy-site <religion> <site name>."));
                    return true;
                }
                plugin.world().religion(args[2]).ifPresentOrElse(religion -> {
                    if (!religion.founder().equals(player.getUniqueId())) {
                        sender.sendMessage(Text.color("&cOnly the founder can add holy sites."));
                        return;
                    }
                    String site = String.join(" ", Arrays.copyOfRange(args, 3, args.length));
                    religion.holySites().add(site);
                    religion.addInfluence(10);
                    plugin.history().record("Religion", religion.name() + " declared " + site + " a holy site.");
                    sender.sendMessage(Text.color("&aHoly site added."));
                }, () -> sender.sendMessage(Text.color("&cReligion not found.")));
            }
            default -> sender.sendMessage(Text.color("&cUnknown religion command."));
        }
        return true;
    }

    private void showReligion(CommandSender sender, com.lifeciv.model.Religion religion) {
        sender.sendMessage(Text.color("&6&lReligion: " + religion.name()));
        sender.sendMessage(Text.color("&7Followers: &a" + religion.followers().size() + " &8| &7Influence: &d" + religion.influence()));
        sender.sendMessage(Text.color("&7Donations: &6" + Text.money(religion.donations(), plugin.currencyName())));
        sender.sendMessage(Text.color("&7Holy Sites: &f" + Text.join(religion.holySites())));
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


    private OccupationClass occupationFor(WorkType workType) {
        return switch (workType.category()) {
            case "Government Work", "Community Work" -> OccupationClass.EMPLOYED;
            case "Influence Work" -> OccupationClass.FREELANCER;
            case "Work" -> OccupationClass.FREELANCER;
            default -> OccupationClass.UNEMPLOYED;
        };
    }

    private double workPay(PlayerProfile profile) {
        double base = plugin.getConfig().getDouble("base-work-pay", 35);
        double jobBonus = switch (profile.workType().category()) {
            case "Government Work" -> 1.35;
            case "Influence Work" -> 1.25;
            case "Community Work" -> 1.2;
            case "Work" -> 1.15;
            default -> 1.0;
        };
        double traitBonus = profile.traits().stream().anyMatch(trait -> trait.name().equals("HARD_WORKER") || trait.name().equals("TALENTED")) ? 1.15 : 1.0;
        return Math.round(base * jobBonus * traitBonus * 100.0) / 100.0;
    }

    private String emptyLabel(String value) {
        return value == null || value.isBlank() ? "None" : value;
    }

    private Double parsePositiveDouble(CommandSender sender, String value, String label) {
        Double amount = parseDouble(sender, value, label);
        if (amount == null) {
            return null;
        }
        if (amount <= 0) {
            sender.sendMessage(Text.color("&c" + label + " must be greater than 0."));
            return null;
        }
        return amount;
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
            return filter(List.of("help", "gui", "menu", "profile", "work", "economy", "eco", "bounty", "nation", "city", "business", "religion", "history", "event", "admin"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("nation")) {
            return filter(List.of("create", "join", "leave", "deposit", "law", "tax", "info"), args[1]);
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("nation") && args[1].equalsIgnoreCase("create")) {
            return filter(Arrays.stream(GovernmentType.values()).map(GovernmentType::label).toList(), args[3]);
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("economy") || args[0].equalsIgnoreCase("eco"))) {
            return filter(List.of("work", "pay", "tax"), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("business")) {
            return filter(List.of("create", "info", "deposit", "work", "salary", "upgrade"), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("religion")) {
            return filter(List.of("create", "join", "info", "donate", "holy-site"), args[1]);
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
