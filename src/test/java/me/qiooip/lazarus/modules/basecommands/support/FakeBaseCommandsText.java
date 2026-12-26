package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsText;
import org.bukkit.ChatColor;
import org.bukkit.enchantments.Enchantment;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public final class FakeBaseCommandsText implements BaseCommandsText {

    public final Map<String, String> enchantIds = new HashMap<>();
    public final Map<Enchantment, String> enchantNames = new HashMap<>();
    public String[] enchantmentNames = new String[]{"AQUA_AFFINITY", "SHARPNESS"};
    public int formatDurationCalls;
    public long lastDuration;

    @Override
    public String translate(String value) {
        return ChatColor.translateAlternateColorCodes('&', value);
    }

    @Override
    public String joinArray(String[] array, String delimiter, int start) {
        if(array.length < start) return "";
        return String.join(this.translate(delimiter),
            Arrays.copyOfRange(array, start - 1, array.length));
    }

    @Override
    public String enchantId(String name) {
        return this.enchantIds.getOrDefault(name, "Unknown enchantment");
    }

    @Override
    public String enchantName(Enchantment enchantment) {
        String name = this.enchantNames.get(enchantment);
        return name != null ? name : enchantment.getName();
    }

    @Override
    public String entityName(String type) {
        String lower = type.toLowerCase();
        if(!lower.contains("_")) {
            return String.valueOf(lower.charAt(0)).toUpperCase() + lower.substring(1);
        }
        return String.join(" ", lower.split("_"));
    }

    @Override
    public String formatDurationWords(long duration) {
        this.formatDurationCalls++;
        this.lastDuration = duration;
        return "DUR" + duration;
    }

    @Override
    public boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch(NumberFormatException error) {
            return false;
        }
    }

    @Override
    public String[] enchantmentNames() {
        return this.enchantmentNames;
    }
}
