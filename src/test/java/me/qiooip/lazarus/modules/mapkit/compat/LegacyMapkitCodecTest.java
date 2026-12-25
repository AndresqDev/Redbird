package me.qiooip.lazarus.modules.mapkit.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMapkitCodec;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LegacyMapkitCodecTest {

    @Test
    void emptyAndNullInputsMatchInventoryUtilsFastPaths() {
        LegacyMapkitCodec codec = new LegacyMapkitCodec();
        assertEquals("", codec.encode(new ItemStack[0]));
        assertEquals("", codec.encode(null));
        assertEquals(0, codec.decode("").length);
        assertEquals(0, codec.decode(null).length);
    }

    @Test
    void malformedDataPropagatesInventoryUtilsFailure() {
        LegacyMapkitCodec codec = new LegacyMapkitCodec();
        assertThrows(IllegalStateException.class, () -> codec.decode("AAAA"));
    }
}
