package me.qiooip.lazarus.modules.enchantlimiter.support;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.enchantments.EnchantmentTarget;
import org.bukkit.inventory.ItemStack;

public final class TestEnchantments {

    public static final Enchantment DAMAGE_ALL = register("TEST_DAMAGE_ALL", 9001);
    public static final Enchantment FIRE_ASPECT = register("TEST_FIRE_ASPECT", 9002);
    public static final Enchantment DURABILITY = register("TEST_DURABILITY", 9003);

    private TestEnchantments() {
    }

    private static Enchantment register(String name, int id) {
        Enchantment enchantment = new FakeEnchantment(name, id);
        Enchantment.registerEnchantment(enchantment);
        return enchantment;
    }

    private static final class FakeEnchantment extends Enchantment {

        private final String name;

        private FakeEnchantment(String name, int id) {
            super(id);
            this.name = name;
        }

        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public int getMaxLevel() {
            return 10;
        }

        @Override
        public int getStartLevel() {
            return 1;
        }

        @Override
        public EnchantmentTarget getItemTarget() {
            return EnchantmentTarget.ALL;
        }

        @Override
        public boolean conflictsWith(Enchantment enchantment) {
            return false;
        }

        @Override
        public boolean canEnchantItem(ItemStack itemStack) {
            return false;
        }
    }
}
