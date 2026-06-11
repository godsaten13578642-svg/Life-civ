package com.lifeciv.util;

import java.text.DecimalFormat;
import java.util.Collection;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;

public final class Text {
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.##");

    private Text() {
    }

    public static String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public static String money(double amount, String currency) {
        return MONEY.format(amount) + " " + currency;
    }

    public static String join(Collection<String> values) {
        if (values.isEmpty()) {
            return "None";
        }
        return values.stream().collect(Collectors.joining(", "));
    }
}
