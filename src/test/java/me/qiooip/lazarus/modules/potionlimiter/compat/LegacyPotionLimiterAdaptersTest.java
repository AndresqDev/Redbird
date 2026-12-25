package me.qiooip.lazarus.modules.potionlimiter.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyPotionLimiterMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyPotionLimiterScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyPotionLimits;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimit;
import me.qiooip.lazarus.modules.potionlimiter.support.TestBukkitServer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyPotionLimiterAdaptersTest {

    @Test
    void limitsReadLimitersFileSkippingMinusOneAndParsingTypeLevelExtended() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ConfigFile limitersFile = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            Set<String> keys = new LinkedHashSet<>(Arrays.asList("SPEED", "SLOW", "INCREASE_DAMAGE"));
            when(lazarus.getLimitersFile()).thenReturn(limitersFile);
            when(limitersFile.getSection("POTION_LIMITER")).thenReturn(section);
            when(section.getKeys(false)).thenReturn(keys);
            when(section.getInt(anyString())).thenAnswer(invocation -> {
                String path = invocation.getArgument(0);
                if(path.equals("SPEED.LEVEL")) return -1;
                if(path.equals("SLOW.LEVEL")) return 1;
                if(path.equals("INCREASE_DAMAGE.LEVEL")) return 0;
                return 0;
            });
            when(section.getBoolean(anyString())).thenAnswer(invocation ->
                invocation.<String>getArgument(0).equals("INCREASE_DAMAGE.EXTENDED"));
            field.set(null, lazarus);

            List<PotionLimit> limits = new LegacyPotionLimits().load();

            assertEquals(2, limits.size());
            assertSame(PotionEffectType.SLOW, limits.get(0).type());
            assertEquals(1, limits.get(0).level());
            assertFalse(limits.get(0).extended());
            assertSame(PotionEffectType.INCREASE_DAMAGE, limits.get(1).type());
            assertEquals(0, limits.get(1).level());
            assertTrue(limits.get(1).extended());
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void messagesReadLiveLanguagePrefixAndDenyMessage() {
        String oldPrefix = Language.PREFIX;
        String oldDeny = Language.POTION_LIMITER_DENY_MESSAGE;
        try {
            Language.PREFIX = "LP";
            Language.POTION_LIMITER_DENY_MESSAGE = "deny";
            LegacyPotionLimiterMessages messages = new LegacyPotionLimiterMessages();
            assertEquals("LPdeny", messages.denyMessage());
            Language.POTION_LIMITER_DENY_MESSAGE = "changed";
            assertEquals("LPchanged", messages.denyMessage());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.POTION_LIMITER_DENY_MESSAGE = oldDeny;
        }
    }

    @Test
    void schedulerRunsSyncThroughTasksAndPluginInstance() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            field.set(null, plugin);
            LegacyPotionLimiterScheduler scheduler = new LegacyPotionLimiterScheduler();
            boolean[] ran = { false };

            scheduler.runSync(() -> ran[0] = true);

            org.mockito.ArgumentCaptor<Runnable> captor =
                org.mockito.ArgumentCaptor.forClass(Runnable.class);
            verify(server.scheduler()).runTask(eq(plugin), captor.capture());
            captor.getValue().run();
            assertTrue(ran[0]);
        } finally {
            field.set(null, old);
        }
    }
}
