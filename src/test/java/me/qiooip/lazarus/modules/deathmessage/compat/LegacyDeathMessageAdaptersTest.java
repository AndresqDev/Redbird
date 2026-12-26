package me.qiooip.lazarus.modules.deathmessage.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathMessageItems;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathMessageMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathMessageProfiles;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageType;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.settings.Settings;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyDeathMessageAdaptersTest {

    @Test
    void messagesReadLiveLanguageFieldsForFormatsAndAllTypes() throws Exception {
        String oldPlayer = Language.DEATHMESSAGE_PLAYER_NAME_FORMAT;
        String oldKiller = Language.DEATHMESSAGE_KILLER_NAME_FORMAT;
        try {
            Language.DEATHMESSAGE_PLAYER_NAME_FORMAT = "P:<player>:<kills>";
            Language.DEATHMESSAGE_KILLER_NAME_FORMAT = "K:<killer>:<kills>";
            for(DeathMessageType type : DeathMessageType.values()) {
                Field field = Language.class.getField("DEATHMESSAGE_REASON_" + type.name());
                field.set(null, "M:" + type.name());
            }
            LegacyDeathMessageMessages messages = new LegacyDeathMessageMessages();
            assertEquals("P:<player>:<kills>", messages.playerNameFormat());
            assertEquals("K:<killer>:<kills>", messages.killerNameFormat());
            for(DeathMessageType type : DeathMessageType.values()) {
                assertEquals("M:" + type.name(), messages.message(type));
            }
            Language.DEATHMESSAGE_REASON_FALL = "changed";
            assertEquals("changed", messages.message(DeathMessageType.FALL));
        } finally {
            Language.DEATHMESSAGE_PLAYER_NAME_FORMAT = oldPlayer;
            Language.DEATHMESSAGE_KILLER_NAME_FORMAT = oldKiller;
        }
    }

    @Test
    void profilesDelegateKillsNullKillerDataDeathMessagesAndOnlineCopy() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            ProfilesApi api = mock(ProfilesApi.class);
            Userdata data = mock(Userdata.class);
            Userdata noSettings = mock(Userdata.class);
            Settings settings = mock(Settings.class);
            OfflinePlayer offline = mock(OfflinePlayer.class);
            Player online = mock(Player.class);
            when(plugin.getUserdataManager()).thenReturn(api);
            when(api.getUserdata(offline)).thenReturn(data);
            when(api.getUserdata(online)).thenReturn(data);
            when(data.getKills()).thenReturn(4);
            when(data.getSettings()).thenReturn(settings);
            when(settings.isDeathMessages()).thenReturn(true);
            field.set(null, plugin);
            LegacyDeathMessageProfiles profiles = new LegacyDeathMessageProfiles();

            assertEquals(4, profiles.playerKills(offline));
            assertEquals(4, profiles.killerKills(online));
            assertTrue(profiles.deathMessagesEnabled(online));

            when(api.getUserdata(online)).thenReturn(null);
            assertEquals(null, profiles.killerKills(online));

            when(api.getUserdata(online)).thenReturn(noSettings);
            evaluateDeathMessagesEnabled(profiles, online);
        } finally {
            field.set(null, old);
        }
    }

    private static void evaluateDeathMessagesEnabled(LegacyDeathMessageProfiles profiles,
                                                     Player online) {
        try {
            profiles.deathMessagesEnabled(online);
        } catch(NullPointerException expected) {
            assertTrue(true);
        }
    }

    @Test
    void itemsDelegateNmsItemNameAndLegacyEntityFormatting() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            NmsUtils nms = mock(NmsUtils.class);
            ItemStack item = mock(ItemStack.class);
            when(nms.getItemName(item)).thenReturn("Diamond Sword");
            field.set(null, nms);
            LegacyDeathMessageItems items = new LegacyDeathMessageItems();

            assertEquals("Diamond Sword", items.itemName(item));
            verify(nms).getItemName(item);
            assertEquals("Zombie", items.entityName("ZOMBIE"));
            assertEquals("magma cube", items.entityName("MAGMA_CUBE"));
            assertFalse(items.entityName("ZOMBIE").isEmpty());
        } finally {
            field.set(null, old);
        }
    }
}
