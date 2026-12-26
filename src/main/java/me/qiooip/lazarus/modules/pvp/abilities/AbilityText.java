package me.qiooip.lazarus.modules.pvp.abilities;

import me.qiooip.lazarus.modules.pvp.domain.TextFormat;
import org.bukkit.ChatColor;
import org.bukkit.potion.PotionEffect;

import java.util.List;
import java.util.StringJoiner;

public final class AbilityText {

    private AbilityText() {
    }

    public static String translate(String value) {
        return ChatColor.translateAlternateColorCodes('&', value);
    }

    public static String formatDurationWords(long millis) {
        return TextFormat.formatDurationWords(millis);
    }

    public static String effectName(PotionEffect effect) {
        String base = effectTypeName(effect.getType().getName());
        if(effect.getAmplifier() == 0) return base;
        return base + " " + effectLevel(effect.getAmplifier());
    }

    private static String effectTypeName(String name) {
        switch(name) {
            case "ABSORPTION": return "Absorption";
            case "BLINDNESS": return "Blindness";
            case "CONFUSION": return "Confusion";
            case "DAMAGE_RESISTANCE": return "Resistance";
            case "FAST_DIGGING": return "Haste";
            case "FIRE_RESISTANCE": return "Fire Resistance";
            case "HARM": return "Instant Damage";
            case "HEAL": return "Instant Health";
            case "HEALTH_BOOST": return "Health Boost";
            case "HUNGER": return "Hunger";
            case "INCREASE_DAMAGE": return "Strength";
            case "INVISIBILITY": return "Invisibility";
            case "JUMP": return "Jump";
            case "NIGHT_VISION": return "Night Vision";
            case "POISON": return "Poison";
            case "REGENERATION": return "Regeneration";
            case "SATURATION": return "Saturation";
            case "SLOW": return "Slowness";
            case "SLOW_DIGGING": return "Slow Digging";
            case "SPEED": return "Speed";
            case "WATER_BREATHING": return "Water Breathing";
            case "WEAKNESS": return "Weakness";
            case "WITHER": return "Wither";
            default: return "Unknown potion effect";
        }
    }

    private static String effectLevel(int amplifier) {
        switch(amplifier) {
            case 0: return "";
            case 1: return "II";
            case 2: return "III";
            case 3: return "IV";
            case 4: return "V";
            case 5: return "VI";
            case 6: return "VII";
            case 7: return "VIII";
            case 8: return "IX";
            case 9: return "X";
            default: return "Unknown potion effect level";
        }
    }

    public static String effectList(List<PotionEffect> effects, String format) {
        StringJoiner joiner = new StringJoiner("\n");
        for(PotionEffect effect : effects) {
            joiner.add(format
                .replace("<effectName>", effectName(effect))
                .replace("<duration>", String.valueOf(effect.getDuration() / 20)));
        }
        return joiner.toString();
    }
}
