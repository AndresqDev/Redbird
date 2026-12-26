package me.qiooip.lazarus.modules.pvp.abilities;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public final class AbilityUtils {

    private AbilityUtils() {
    }

    public static List<PotionEffect> loadEffects(ConfigurationSection abilitySection) {
        return loadEffects(abilitySection, "EFFECTS");
    }

    public static List<PotionEffect> loadEffects(ConfigurationSection abilitySection, String section) {
        List<PotionEffect> effects = new ArrayList<>();
        ConfigurationSection effectSection = abilitySection.getConfigurationSection(section);

        effectSection.getKeys(false).forEach(effect -> {
            PotionEffectType type = PotionEffectType.getByName(effect);
            if(type == null) return;

            effects.add(new PotionEffect(type, effectSection.getInt(effect + ".DURATION") * 20,
                effectSection.getInt(effect + ".LEVEL") - 1));
        });

        return effects;
    }
}
