package me.qiooip.lazarus.modules.profiles.storage;

import me.qiooip.lazarus.userdata.settings.Settings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsCodecTest {

    private final SettingsCodec codec = new SettingsCodec();

    @Test
    void encodesFlagsInLegacyBitOrder() {
        Settings settings = new Settings();
        settings.setFoundOre(true);
        settings.setSounds(false);
        settings.setMessages(true);
        settings.setScoreboard(false);
        settings.setDeathMessages(true);
        settings.setPublicChat(false);
        settings.setCobble(true);
        settings.setLightning(false);

        assertEquals("10101010", this.codec.encode(settings));
    }

    @Test
    void encodesAllTrueAndAllFalse() {
        Settings allTrue = new Settings();
        Settings allFalse = new Settings(
            false, false, false, false, false, false, false, false);

        assertEquals("11111111", this.codec.encode(allTrue));
        assertEquals("00000000", this.codec.encode(allFalse));
    }

    @Test
    void decodesFlagsInLegacyBitOrder() {
        Settings settings = this.codec.decode("10101010");

        assertTrue(settings.isFoundOre());
        assertFalse(settings.isSounds());
        assertTrue(settings.isMessages());
        assertFalse(settings.isScoreboard());
        assertTrue(settings.isDeathMessages());
        assertFalse(settings.isPublicChat());
        assertTrue(settings.isCobble());
        assertFalse(settings.isLightning());
    }

    @Test
    void decodesNullAndEmptyToDefaultsAllTrue() {
        Settings fromNull = this.codec.decode(null);
        Settings fromEmpty = this.codec.decode("");

        assertAllTrue(fromNull);
        assertAllTrue(fromEmpty);
    }

    @Test
    void treatsAnyNonZeroCharacterAsTrueAndUsesOnlyFirstEightCharacters() {
        Settings settings = this.codec.decode("0x0y0z0w01");

        assertFalse(settings.isFoundOre());
        assertTrue(settings.isSounds());
        assertFalse(settings.isMessages());
        assertTrue(settings.isScoreboard());
        assertFalse(settings.isDeathMessages());
        assertTrue(settings.isPublicChat());
        assertFalse(settings.isCobble());
        assertTrue(settings.isLightning());
    }

    @Test
    void throwsOnStringsShorterThanEightCharacters() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> this.codec.decode("1010101"));
        assertThrows(StringIndexOutOfBoundsException.class, () -> this.codec.decode("0"));
    }

    @Test
    void encodingNullSettingsThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> this.codec.encode(null));
    }

    private static void assertAllTrue(Settings settings) {
        assertTrue(settings.isFoundOre());
        assertTrue(settings.isSounds());
        assertTrue(settings.isMessages());
        assertTrue(settings.isScoreboard());
        assertTrue(settings.isDeathMessages());
        assertTrue(settings.isPublicChat());
        assertTrue(settings.isCobble());
        assertTrue(settings.isLightning());
    }
}
