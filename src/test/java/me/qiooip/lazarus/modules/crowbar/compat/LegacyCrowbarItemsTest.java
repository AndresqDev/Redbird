package me.qiooip.lazarus.modules.crowbar.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyCrowbarItems;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyCrowbarItemsTest {

    @Test
    void createsSpawnerThroughNms() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            NmsUtils nms = mock(NmsUtils.class);
            ItemStack spawner = mock(ItemStack.class);
            when(nms.createMobSpawnerItemStack(EntityType.PIG, "§a§lPIG Spawner"))
                .thenReturn(spawner);
            field.set(null, nms);

            assertSame(spawner, new LegacyCrowbarItems()
                .createSpawner(EntityType.PIG, "§a§lPIG Spawner"));
            verify(nms).createMobSpawnerItemStack(EntityType.PIG, "§a§lPIG Spawner");
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void applyMetaUsesItemBuilderSetNameAndLoreThenSetItemMeta() {
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(item.getItemMeta()).thenReturn(meta);
        List<String> lore = Arrays.asList("§5Spawners: §a{§c2§a}", "§5Portals: §a{§c3§a}");

        new LegacyCrowbarItems().applyMeta(item, "§3§lCrowbar", lore);

        verify(meta).setDisplayName("§3§lCrowbar");
        verify(meta).setLore(lore);
        verify(item).setItemMeta(meta);
    }
}
