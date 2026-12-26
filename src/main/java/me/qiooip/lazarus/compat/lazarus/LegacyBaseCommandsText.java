package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsText;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.enchantments.Enchantment;

public final class LegacyBaseCommandsText implements BaseCommandsText {

    @Override
    public String translate(String value) {
        return Color.translate(value);
    }

    @Override
    public String joinArray(String[] array, String delimiter, int start) {
        return StringUtils.joinArray(array, delimiter, start);
    }

    @Override
    public String enchantId(String name) {
        return StringUtils.getEnchantName(name);
    }

    @Override
    public String enchantName(Enchantment enchantment) {
        return StringUtils.getEnchantName(enchantment);
    }

    @Override
    public String entityName(String type) {
        return StringUtils.getEntityName(type);
    }

    @Override
    public String formatDurationWords(long duration) {
        return StringUtils.formatDurationWords(duration);
    }

    @Override
    public boolean isInteger(String value) {
        return StringUtils.isInteger(value);
    }

    @Override
    public String[] enchantmentNames() {
        return StringUtils.ENCHANTMENT_NAMES;
    }
}
