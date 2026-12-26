package me.qiooip.lazarus.modules.display.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.classes.manager.PvpClassManager;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayFormatting;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayLunar;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayNms;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayScoreboardAbilities;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayScoreboardPvpClass;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayScoreboardTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayServer;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplaySotw;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayStaff;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.support.FakePlayerScoreboard;
import me.qiooip.lazarus.modules.display.support.TestDisplayBukkitServer;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.sotw.api.SotwApi;
import me.qiooip.lazarus.modules.staff.api.StaffModeApi;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatApi;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.abilities.AbilitiesTimer;
import me.qiooip.lazarus.timer.abilities.GlobalAbilitiesTimer;
import me.qiooip.lazarus.timer.custom.CustomTimer;
import me.qiooip.lazarus.timer.scoreboard.AppleTimer;
import me.qiooip.lazarus.timer.scoreboard.ArcherTagTimer;
import me.qiooip.lazarus.timer.scoreboard.EotwTimer;
import me.qiooip.lazarus.timer.scoreboard.SotwTimer;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import me.qiooip.lazarus.timer.type.SystemTimer;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PotionEffectEvent;
import org.bukkit.potion.PotionEffect;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyDisplayServiceAdaptersTest {

    private static Object getStatic(Class<?> type, String field) throws Exception {
        Field target = type.getDeclaredField(field);
        target.setAccessible(true);
        return target.get(null);
    }

    private static void setStatic(Class<?> type, String field, Object value) throws Exception {
        Field target = type.getDeclaredField(field);
        target.setAccessible(true);
        target.set(null, value);
    }

    @Test
    void formattingDelegatesToColorAndStringUtils() {
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;
        try {
            Language.WORLD_NAMES_OVERWORLD = "Overworld";
            LegacyDisplayFormatting formatting = new LegacyDisplayFormatting();
            World world = mock(World.class);
            when(world.getEnvironment()).thenReturn(Environment.NORMAL);
            Location location = new Location(world, 1.5, 2.5, 3.5);

            assertEquals("§aHello §lThere", formatting.translate("&aHello &lThere"));
            assertEquals("1, 2, 3", formatting.getLocationName(location));
            assertEquals("1, 3", formatting.getLocationNameWithoutY(location));
            assertEquals("Overworld", formatting.getWorldName(location));
            assertEquals(me.qiooip.lazarus.utils.StringUtils.formatMillis(3661000L), formatting.formatMillis(3661000L));
        } finally {
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
        }
    }

    @Test
    void serverAdapterDelegatesOnlinePlayersMaxPlayersExecutorFullyEnabledAndPotionEffect() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        Object oldNms = getStatic(NmsUtils.class, "instance");
        try(TestDisplayBukkitServer bukkit = TestDisplayBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            NmsUtils nms = mock(NmsUtils.class);
            Executor executor = mock(Executor.class);
            Player player = mock(Player.class);
            PotionEffect effect = mock(PotionEffect.class);
            PotionEffectEvent event = mock(PotionEffectEvent.class);
            when(plugin.isFullyEnabled()).thenReturn(true);
            when(nms.getBukkitExecutor()).thenReturn(executor);
            when(event.getEffect()).thenReturn(effect);
            setStatic(Lazarus.class, "instance", plugin);
            setStatic(NmsUtils.class, "instance", nms);
            bukkit.online.add(player);
            bukkit.maxPlayers = 77;
            LegacyDisplayServer server = new LegacyDisplayServer();

            assertEquals(bukkit.online, server.onlinePlayers());
            assertEquals(77, server.maxPlayers());
            assertSame(executor, server.bukkitExecutor());
            assertTrue(server.fullyEnabled());
            assertSame(effect, server.getPotionEffect(event));
            verify(nms).getBukkitExecutor();
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
            setStatic(NmsUtils.class, "instance", oldNms);
        }
    }

    @Test
    void nmsAndLunarAdaptersDelegateToSingletons() throws Exception {
        Object oldNms = getStatic(NmsUtils.class, "instance");
        Object oldLunar = getStatic(com.lunarclient.bukkitapi.LunarClientAPI.class, "instance");
        try {
            NmsUtils nms = mock(NmsUtils.class);
            Player player = mock(Player.class);
            Player viewer = mock(Player.class);
            PlayerScoreboard scoreboard = mock(PlayerScoreboard.class);
            PlayerTab tab = mock(PlayerTab.class);
            when(nms.getNewPlayerScoreboard(player)).thenReturn(scoreboard);
            when(nms.getNewPlayerTab(player)).thenReturn(tab);
            when(nms.getClientVersion(player)).thenReturn(46);
            setStatic(NmsUtils.class, "instance", nms);
            LegacyDisplayNms adapter = new LegacyDisplayNms();

            assertSame(scoreboard, adapter.newPlayerScoreboard(player));
            assertSame(tab, adapter.newPlayerTab(player));
            assertEquals(46, adapter.clientVersion(player));
            adapter.sendHeaderAndFooter(player);
            verify(nms).sendHeaderAndFooter(player);

            setStatic(com.lunarclient.bukkitapi.LunarClientAPI.class, "instance", null);
            List<String> nametag = Arrays.asList("line1", "line2");
            org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class,
                () -> new LegacyDisplayLunar().overrideNametag(player, nametag, viewer));
        } finally {
            setStatic(NmsUtils.class, "instance", oldNms);
            setStatic(com.lunarclient.bukkitapi.LunarClientAPI.class, "instance", oldLunar);
        }
    }

    @Test
    void factionsClaimsAndStaffAdaptersReadLegacySingletonsLive() throws Exception {
        Object oldFactions = getStatic(FactionsManager.class, "instance");
        Object oldClaims = getStatic(ClaimManager.class, "instance");
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try {
            FactionsManager factions = mock(FactionsManager.class);
            ClaimManager claims = mock(ClaimManager.class);
            Lazarus plugin = mock(Lazarus.class);
            StaffModeApi staff = mock(StaffModeApi.class);
            VanishApi vanish = mock(VanishApi.class);
            StaffChatApi staffChat = mock(StaffChatApi.class);
            Player player = mock(Player.class);
            PlayerFaction faction = mock(PlayerFaction.class);
            Faction claim = mock(Faction.class);
            when(factions.getPlayerFaction(player)).thenReturn(faction);
            when(claims.getFactionAt(player)).thenReturn(claim);
            when(plugin.getStaffModeManager()).thenReturn(staff);
            when(plugin.getVanishManager()).thenReturn(vanish);
            when(plugin.getStaffChatHandler()).thenReturn(staffChat);
            when(staff.isInStaffMode(player)).thenReturn(true, false);
            when(vanish.isVanished(player)).thenReturn(true, false);
            when(staffChat.isStaffChatEnabled(player)).thenReturn(true, false);
            when(vanish.vanishedAmount()).thenReturn(3);
            setStatic(FactionsManager.class, "instance", factions);
            setStatic(ClaimManager.class, "instance", claims);
            setStatic(Lazarus.class, "instance", plugin);

            assertSame(faction, new LegacyDisplayFactions().getPlayerFaction(player));
            assertSame(claim, new LegacyDisplayClaims().getFactionAt(player));
            LegacyDisplayStaff adapter = new LegacyDisplayStaff();
            assertTrue(adapter.isInStaffMode(player));
            assertTrue(adapter.isVanished(player));
            assertTrue(adapter.isStaffChatEnabled(player));
            assertEquals(3, adapter.vanishedAmount());
            assertEquals(false, adapter.isInStaffMode(player));
            assertEquals(false, adapter.isVanished(player));
            assertEquals(false, adapter.isStaffChatEnabled(player));
        } finally {
            setStatic(FactionsManager.class, "instance", oldFactions);
            setStatic(ClaimManager.class, "instance", oldClaims);
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    @Test
    void profilesAndSotwAdaptersDelegateToPluginApis() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try {
            Lazarus plugin = mock(Lazarus.class);
            ProfilesApi profiles = mock(ProfilesApi.class);
            SotwApi sotw = mock(SotwApi.class);
            Player player = mock(Player.class);
            Userdata userdata = mock(Userdata.class);
            when(plugin.getUserdataManager()).thenReturn(profiles);
            when(plugin.getSotwHandler()).thenReturn(sotw);
            when(profiles.getUserdata(player)).thenReturn(userdata);
            when(sotw.isUnderSotwProtection(player)).thenReturn(true, false);
            setStatic(Lazarus.class, "instance", plugin);

            assertSame(userdata, new LegacyDisplayProfiles().getUserdata(player));
            LegacyDisplaySotw adapter = new LegacyDisplaySotw();
            assertTrue(adapter.isUnderSotwProtection(player));
            assertEquals(false, adapter.isUnderSotwProtection(player));
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    @Test
    void scoreboardTimersAdapterPreservesIterationAndActiveChecks() throws Exception {
        Object oldTimers = getStatic(TimerManager.class, "instance");
        try {
            TimerManager manager = mock(TimerManager.class);
            Player player = mock(Player.class);
            PlayerScoreboard scoreboard = mock(PlayerScoreboard.class);
            SotwTimer sotw = mock(SotwTimer.class);
            AppleTimer apple = mock(AppleTimer.class);
            EotwTimer system = mock(EotwTimer.class);
            AppleTimer inactive = mock(AppleTimer.class);
            when(sotw.isActive()).thenReturn(true);
            when(sotw.getPlaceholder(player)).thenReturn("sotw-p");
            when(sotw.getScoreboardEntry(player)).thenReturn("sotw-e");
            when(apple.isActive(player)).thenReturn(true);
            when(apple.getPlaceholder()).thenReturn("apple-p");
            when(apple.getScoreboardEntry(player)).thenReturn("apple-e");
            when(system.isActive()).thenReturn(true);
            when(system.getPlaceholder()).thenReturn("sys-p");
            when(system.getScoreboardEntry()).thenReturn("sys-e");
            when(inactive.isActive(player)).thenReturn(false);
            List<ScoreboardTimer> timers = new ArrayList<>();
            timers.add(sotw);
            timers.add(apple);
            timers.add(system);
            timers.add(inactive);
            when(manager.getScoreboardTimers()).thenReturn(timers);
            ArcherTagTimer archer = mock(ArcherTagTimer.class);
            when(archer.isActive(player)).thenReturn(true);
            when(manager.getArcherTagTimer()).thenReturn(archer);
            CustomTimer custom = mock(CustomTimer.class);
            when(manager.getCustomTimer()).thenReturn(custom);
            setStatic(TimerManager.class, "instance", manager);

            LegacyDisplayScoreboardTimers adapter = new LegacyDisplayScoreboardTimers();
            List<String> entries = new ArrayList<>();
            adapter.visitActiveScoreboardTimers(player, (placeholder, entry) ->
                entries.add(placeholder + "=" + entry));

            assertEquals(Arrays.asList("sotw-p=sotw-e", "apple-p=apple-e", "sys-p=sys-e"), entries);
            assertTrue(adapter.isArcherTagActive(player));
            adapter.handleCustomTimer(scoreboard);
            verify(custom).handleScoreboardUpdate(scoreboard);
        } finally {
            setStatic(TimerManager.class, "instance", oldTimers);
        }
    }

    @Test
    void scoreboardAbilitiesAdapterDelegatesToTimerManager() throws Exception {
        Object oldTimers = getStatic(TimerManager.class, "instance");
        try {
            TimerManager manager = mock(TimerManager.class);
            Player player = mock(Player.class);
            GlobalAbilitiesTimer global = mock(GlobalAbilitiesTimer.class);
            AbilitiesTimer abilities = mock(AbilitiesTimer.class);
            Map<String, String> map = Collections.singletonMap("a", "b");
            when(global.isActive(player)).thenReturn(true);
            when(global.getTimeLeft(player)).thenReturn("10s");
            when(abilities.getActiveAbilities(player)).thenReturn(map);
            when(manager.getGlobalAbilitiesTimer()).thenReturn(global);
            when(manager.getAbilitiesTimer()).thenReturn(abilities);
            setStatic(TimerManager.class, "instance", manager);

            LegacyDisplayScoreboardAbilities adapter = new LegacyDisplayScoreboardAbilities();

            assertTrue(adapter.isGlobalCooldownActive(player));
            assertEquals("10s", adapter.globalCooldownTimeLeft(player));
            assertSame(map, adapter.activeAbilities(player));
        } finally {
            setStatic(TimerManager.class, "instance", oldTimers);
        }
    }

    @Test
    void pvpClassAdapterAppliesOnlyWarmupOrActiveClass() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try {
            Lazarus plugin = mock(Lazarus.class);
            PvpClassManager manager = mock(PvpClassManager.class);
            Player player = mock(Player.class);
            FakePlayerScoreboard scoreboard = new FakePlayerScoreboard();
            when(plugin.getPvpClassManager()).thenReturn(manager);
            when(manager.getWarmupOrActivePvpClass(player)).thenReturn(null);
            setStatic(Lazarus.class, "instance", plugin);

            LegacyDisplayScoreboardPvpClass adapter = new LegacyDisplayScoreboardPvpClass();
            adapter.applyActivePvpClass(player, scoreboard);
            assertTrue(scoreboard.calls.isEmpty());
            verify(manager).getWarmupOrActivePvpClass(player);
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }
}
