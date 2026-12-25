package me.qiooip.lazarus.modules.potionlimiter.api;

import org.bukkit.potion.PotionEffectType;

public final class PotionLimit {

    private final PotionEffectType type;
    private final int level;
    private final boolean extended;

    public PotionLimit(PotionEffectType type, int level, boolean extended) {
        this.type = type;
        this.level = level;
        this.extended = extended;
    }

    public PotionEffectType type() {
        return this.type;
    }

    public int level() {
        return this.level;
    }

    public boolean extended() {
        return this.extended;
    }
}
