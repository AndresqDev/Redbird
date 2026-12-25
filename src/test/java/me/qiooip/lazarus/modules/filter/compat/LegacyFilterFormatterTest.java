package me.qiooip.lazarus.modules.filter.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFilterFormatter;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LegacyFilterFormatterTest {

    @Test
    void delegatesMaterialParsingNamesCapitalizationAndJoining() throws Exception {
        Field byName = ItemUtils.class.getDeclaredField("ITEMS_BY_NAME");
        Field byMaterial = ItemUtils.class.getDeclaredField("ITEMS_BY_MATERIAL");
        byName.setAccessible(true);
        byMaterial.setAccessible(true);
        Object oldByName = byName.get(null);
        Object oldByMaterial = byMaterial.get(null);

        try {
            byName.set(null, new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
            byMaterial.set(null, new HashMap<>());
            LegacyFilterFormatter formatter = new LegacyFilterFormatter();

            assertEquals(Material.IRON_ORE, formatter.parseMaterial("IRON_ORE"));
            assertEquals(Material.WOOL, formatter.parseMaterial("35:1"));
            assertEquals(Material.INK_SACK, formatter.parseMaterial("351:1"));
            assertNull(formatter.parseMaterial("unknown"));
            assertEquals("iron ore", formatter.materialName(Material.IRON_ORE));
            assertEquals("Hello world", formatter.capitalize("hello world"));
            assertEquals("A, B", formatter.joinList(Arrays.asList("A", "B"), ", ", 1));
            assertEquals("B", formatter.joinList(Arrays.asList("A", "B"), ", ", 2));
            assertEquals("", formatter.joinList(Arrays.asList("A", "B"), ", ", 4));
        } finally {
            byName.set(null, oldByName);
            byMaterial.set(null, oldByMaterial);
        }
    }
}
