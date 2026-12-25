package me.qiooip.lazarus.modules.settings.support;

import me.qiooip.lazarus.modules.settings.api.SettingsInventories;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class FakeSettingsInventories implements SettingsInventories {

    public final List<CreatedInventory> created = new ArrayList<>();
    public final List<LoreCall> loreCalls = new ArrayList<>();

    @Override
    public Inventory createInventory(Player player, int size, String title) {
        Inventory inventory = mock(Inventory.class);
        Map<Integer, ItemStack> items = new HashMap<>();
        when(inventory.getName()).thenReturn(title);
        when(inventory.getSize()).thenReturn(size);
        when(inventory.getItem(anyInt())).thenAnswer(invocation -> items.get(invocation.getArgument(0)));
        doAnswer(invocation -> {
            items.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(inventory).setItem(anyInt(), any());
        this.created.add(new CreatedInventory(player, size, title, inventory, items));
        return inventory;
    }

    @Override
    public ItemStack applyLore(ItemStack item, List<String> lore) {
        this.loreCalls.add(new LoreCall(item, lore));
        return item;
    }

    public static final class CreatedInventory {

        public final Player player;
        public final int size;
        public final String title;
        public final Inventory inventory;
        public final Map<Integer, ItemStack> items;

        private CreatedInventory(Player player, int size, String title, Inventory inventory,
                                 Map<Integer, ItemStack> items) {
            this.player = player;
            this.size = size;
            this.title = title;
            this.inventory = inventory;
            this.items = items;
        }
    }

    public static final class LoreCall {

        public final ItemStack item;
        public final List<String> lore;

        private LoreCall(ItemStack item, List<String> lore) {
            this.item = item;
            this.lore = lore;
        }
    }
}
