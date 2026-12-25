package me.qiooip.lazarus.modules.disabledblocks.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDisabledBlocksFormatter;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LegacyDisabledBlocksFormatterTest {

    @Test
    void materialNameUsesLiveLegacyMaterialMap() throws Exception {
        Field field = ItemUtils.class.getDeclaredField("ITEMS_BY_MATERIAL");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Map<String, String> names = new HashMap<>();
            names.put("1:0", "StoneItem");
            field.set(null, names);
            LegacyDisabledBlocksFormatter formatter = new LegacyDisabledBlocksFormatter();

            assertEquals("StoneItem", formatter.materialName(Material.STONE));
            assertNull(formatter.materialName(Material.DIRT));

            names.put("3:0", "DirtItem");
            assertEquals("DirtItem", formatter.materialName(Material.DIRT));
        } finally {
            field.set(null, old);
        }
    }
}
