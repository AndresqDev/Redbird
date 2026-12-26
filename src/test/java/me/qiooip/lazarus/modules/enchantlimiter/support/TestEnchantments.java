package me.qiooip.lazarus.modules.enchantlimiter.support;

import org.bukkit.enchantments.Enchantment;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestEnchantments {

    public static final Enchantment DAMAGE_ALL = register("TEST_DAMAGE_ALL", 9001);
    public static final Enchantment FIRE_ASPECT = register("TEST_FIRE_ASPECT", 9002);
    public static final Enchantment DURABILITY = register("TEST_DURABILITY", 9003);

    private TestEnchantments() {
    }

    private static Enchantment register(String name, int id) {
        Enchantment enchantment = mock(Enchantment.class);
        when(enchantment.getId()).thenReturn(id);
        when(enchantment.getName()).thenReturn(name);
        Enchantment.registerEnchantment(enchantment);
        return enchantment;
    }
}
