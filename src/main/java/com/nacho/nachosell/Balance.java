
package com.nacho.nachosell;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;

public final class Balance {
    private static final Pattern MONEY = Pattern.compile("\\$\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([KMBTkmbt])?");

    private static List<String> sidebarLines(Minecraft mc) {
        ArrayList<String> out = new ArrayList<String>();
        if (mc == null || mc.level == null) {
            return out;
        }
        Scoreboard sb = mc.level.getScoreboard();
        if (sb == null) {
            return out;
        }
        Objective obj = sb.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (obj == null) {
            return out;
        }
        for (PlayerScoreEntry entry : sb.listPlayerScores(obj)) {
            if (entry.isHidden()) continue;
            String owner = entry.owner();
            PlayerTeam team = sb.getPlayersTeam(owner);
            Component name = entry.display() != null ? entry.display() : PlayerTeam.formatNameForTeam((Team)team, (Component)Component.literal((String)owner));
            String raw = name.getString().replaceAll("\u00a7.", "").trim();
            if (raw.isEmpty()) continue;
            out.add(raw);
        }
        return out;
    }

    private static double parseAmount(String num, String suffix) {
        double v = Double.parseDouble(num.replace(",", ""));
        if (suffix == null || suffix.isEmpty()) {
            return v;
        }
        return switch (suffix.toUpperCase(Locale.ROOT)) {
            case "K" -> v * 1000.0;
            case "M" -> v * 1000000.0;
            case "B" -> v * 1.0E9;
            case "T" -> v * 1.0E12;
            default -> v;
        };
    }

    public static Reading read(Minecraft mc) {
        for (String line : Balance.sidebarLines(mc)) {
            Matcher m = MONEY.matcher(line);
            if (!m.find()) continue;
            try {
                double val = Balance.parseAmount(m.group(1), m.group(2));
                return new Reading(m.group(0).replaceAll("\\s+", ""), val, "scoreboard");
            }
            catch (Exception exception) {
            }
        }
        return null;
    }

    public static List<Map<String, Object>> report(Minecraft mc) {
        ArrayList<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        for (String line : Balance.sidebarLines(mc)) {
            Matcher m = MONEY.matcher(line);
            if (!m.find()) continue;
            try {
                double val = Balance.parseAmount(m.group(1), m.group(2));
                LinkedHashMap<String, Object> item = new LinkedHashMap<String, Object>();
                item.put("text", m.group(0).replaceAll("\\s+", ""));
                item.put("value", val);
                item.put("source", "scoreboard");
                item.put("line", line);
                list.add(item);
            }
            catch (Exception exception) {}
        }
        return list;
    }

    public static final class Reading {
        private final String text;
        private final double value;
        private final String source;

        public Reading(String text, double value, String source) {
            this.text = text;
            this.value = value;
            this.source = source;
        }

        public String text() {
            return this.text;
        }

        public double value() {
            return this.value;
        }

        public String source() {
            return this.source;
        }
    }
}


