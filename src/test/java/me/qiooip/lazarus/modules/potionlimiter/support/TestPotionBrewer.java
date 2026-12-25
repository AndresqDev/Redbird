package me.qiooip.lazarus.modules.potionlimiter.support;

import org.bukkit.potion.PotionBrewer;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;

public final class TestPotionBrewer implements PotionBrewer, AutoCloseable {

    private final Field brewerField;
    private final PotionBrewer previous;

    private TestPotionBrewer(Field brewerField, PotionBrewer previous) {
        this.brewerField = brewerField;
        this.previous = previous;
    }

    public static TestPotionBrewer install() {
        try {
            Field field = Class.forName("org.bukkit.potion.Potion").getDeclaredField("brewer");
            field.setAccessible(true);
            PotionBrewer previous = (PotionBrewer) field.get(null);
            TestPotionBrewer brewer = new TestPotionBrewer(field, previous);
            field.set(null, brewer);
            return brewer;
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public static TestPotionBrewer installLight() {
        return install();
    }

    @Override
    public void close() {
        try {
            this.brewerField.set(null, this.previous);
        } catch(IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
    }

    @Override
    public PotionEffect createEffect(PotionEffectType type, int duration, int amplifier) {
        return new PotionEffect(type, duration, amplifier);
    }

    @Override
    public Collection<PotionEffect> getEffectsFromDamage(int damage) {
        if((damage & 15) == 10) {
            int amplifier = (damage & 32) >> 5;
            return Collections.singletonList(new PotionEffect(PotionEffectType.SLOW, 20, amplifier));
        }
        return Collections.emptyList();
    }
}
