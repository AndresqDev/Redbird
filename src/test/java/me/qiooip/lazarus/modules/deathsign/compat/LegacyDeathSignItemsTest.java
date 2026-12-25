package me.qiooip.lazarus.modules.deathsign.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDeathSignItems;
import me.qiooip.lazarus.modules.deathsign.support.TestBukkitServer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyDeathSignItemsTest {

    @Test
    void createsNamedSignWithLoreThroughItemBuilder() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            ItemStack sign = new LegacyDeathSignItems().create("§6DeathSign",
                Arrays.asList("line0", "line1"));
            assertEquals(Material.SIGN, sign.getType());
            assertEquals(1, sign.getAmount());
            assertEquals("§6DeathSign", sign.getItemMeta().getDisplayName());
            assertEquals(Arrays.asList("line0", "line1"), sign.getItemMeta().getLore());
        }
    }
}
