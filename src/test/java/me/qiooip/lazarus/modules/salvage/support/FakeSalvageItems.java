package me.qiooip.lazarus.modules.salvage.support;

import me.qiooip.lazarus.modules.salvage.api.SalvageItems;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class FakeSalvageItems implements SalvageItems {

    public final Set<Material> salvageable = new HashSet<>();
    public final Map<Material, String> names = new EnumMap<>(Material.class);
    public final List<Material> salvageableChecked = new ArrayList<>();
    public final List<ItemStack> cloned = new ArrayList<>();
    public final List<Player> removed = new ArrayList<>();
    public final List<Material> createdMaterials = new ArrayList<>();
    public final List<Integer> createdAmounts = new ArrayList<>();
    public final List<Enchantment> createdEnchantments = new ArrayList<>();
    public final List<Integer> createdLevels = new ArrayList<>();
    public ItemStack reference;
    public int createCalls;

    @Override
    public boolean isSalvageable(Material material) {
        this.salvageableChecked.add(material);
        return this.salvageable.contains(material);
    }

    @Override
    public ItemStack cloneWithZeroDurability(ItemStack item) {
        this.cloned.add(item);
        return this.reference;
    }

    @Override
    public void removeOneItem(Player player) {
        this.removed.add(player);
    }

    @Override
    public ItemStack createItem(Material material, int amount) {
        this.createCalls++;
        this.createdMaterials.add(material);
        this.createdAmounts.add(amount);
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(material);
        when(item.getAmount()).thenReturn(amount);
        return item;
    }

    @Override
    public ItemStack createEnchantedBook(Enchantment enchantment, int level) {
        this.createdEnchantments.add(enchantment);
        this.createdLevels.add(level);
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(Material.ENCHANTED_BOOK);
        when(item.getAmount()).thenReturn(1);
        return item;
    }

    @Override
    public String itemName(ItemStack item) {
        String name = this.names.get(item.getType());
        return name != null ? name : item.getType().name();
    }
}
