package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimit;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimits;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public final class LegacyPotionLimits implements PotionLimits {

    @Override
    public List<PotionLimit> load() {
        List<PotionLimit> limits = new ArrayList<>();
        ConfigurationSection section = Lazarus.getInstance().getLimitersFile()
            .getSection("POTION_LIMITER");

        section.getKeys(false).forEach(type -> {
            int level = section.getInt(type + ".LEVEL");
            if(level == -1) return;

            limits.add(new PotionLimit(PotionEffectType.getByName(type), level,
                section.getBoolean(type + ".EXTENDED")));
        });

        return limits;
    }
}
