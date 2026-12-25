package me.qiooip.lazarus.modules.bottle.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyBottleFilling;
import me.qiooip.lazarus.modules.inventory.api.InventoryApi;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyBottleFillingTest {

    @Test
    void delegatesToLegacyInventoryHandler() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            InventoryApi inventoryHandler = mock(InventoryApi.class);
            Player player = mock(Player.class);
            when(plugin.getInventoryHandler()).thenReturn(inventoryHandler);
            field.set(null, plugin);
            new LegacyBottleFilling().fillWaterBottles(player);
            verify(inventoryHandler).fillWaterBottles(player);
        } finally {
            field.set(null, old);
        }
    }
}
