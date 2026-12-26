package me.qiooip.lazarus.modules.basecommands.api;

import org.bukkit.enchantments.Enchantment;

public interface BaseCommandsText {

    String translate(String value);

    String joinArray(String[] array, String delimiter, int start);

    String enchantId(String name);

    String enchantName(Enchantment enchantment);

    String entityName(String type);

    String formatDurationWords(long duration);

    boolean isInteger(String value);

    String[] enchantmentNames();
}
