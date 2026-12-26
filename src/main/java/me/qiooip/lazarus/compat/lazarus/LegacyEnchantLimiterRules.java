package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterRule;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterRules;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public final class LegacyEnchantLimiterRules implements EnchantLimiterRules {

    @Override
    public List<EnchantLimiterRule> load() {
        List<EnchantLimiterRule> rules = new ArrayList<>();
        ConfigurationSection section = Lazarus.getInstance().getLimitersFile()
            .getSection("ENCHANTMENT_LIMITER");

        section.getKeys(false).forEach(enchantment -> {
            int level = section.getInt(enchantment);
            if(level == -1) return;

            rules.add(new EnchantLimiterRule(enchantment, level));
        });

        return rules;
    }
}
