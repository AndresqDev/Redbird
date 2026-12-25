package me.qiooip.lazarus.modules.stattrak.bukkit;

import me.qiooip.lazarus.modules.stattrak.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.stattrak.support.FakeStattrakClock;
import me.qiooip.lazarus.modules.stattrak.support.FakeStattrakDateFormatter;
import me.qiooip.lazarus.modules.stattrak.support.FakeStattrakSettings;
import me.qiooip.lazarus.modules.stattrak.support.MutableMetaItem;
import me.qiooip.lazarus.modules.stattrak.support.TestStattrakPlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StattrakServiceTest {

    private FakeStattrakSettings settings;
    private FakeStattrakClock clock;
    private FakeStattrakDateFormatter dateFormatter;
    private FakeListenerRegistrar listeners;
    private StattrakService service;
    private TestStattrakPlayer victim;
    private TestStattrakPlayer killer;
    private MutableMetaItem item;

    @BeforeEach
    void setUp() {
        this.settings = new FakeStattrakSettings();
        this.clock = new FakeStattrakClock();
        this.dateFormatter = new FakeStattrakDateFormatter();
        this.listeners = new FakeListenerRegistrar();
        this.service = new StattrakService(this.settings, this.clock, this.dateFormatter,
            this.listeners);
        this.victim = new TestStattrakPlayer("Victim");
        this.killer = new TestStattrakPlayer("Killer");
        this.item = new MutableMetaItem(Material.DIAMOND_SWORD, null);
    }

    private PlayerDeathEvent deathEvent(TestStattrakPlayer victim, Player killer) {
        Player entity = victim.asPlayer();
        if(killer != null) {
            when(entity.getKiller()).thenReturn(killer);
        }
        return new PlayerDeathEvent(entity, new ArrayList<>(), 0, "died");
    }

    private void hold(TestStattrakPlayer player, ItemStack stack) {
        when(player.asPlayer().getItemInHand()).thenReturn(stack);
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnce() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        FakeListenerRegistrar failed = new FakeListenerRegistrar();
        failed.failOnRegisterCall = 0;
        StattrakService service = new StattrakService(this.settings, this.clock,
            this.dateFormatter, failed);
        assertThrows(IllegalStateException.class, service::start);
        service.stop();
        assertTrue(failed.registered.isEmpty());
        assertTrue(failed.unregistered.isEmpty());
    }

    @Test
    void firstKillOnTrackedItemSetsFourLineLoreWithClockAndFormatter() {
        this.hold(this.killer, this.item.item());

        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));

        assertEquals(Arrays.asList("", "§6§lKills§7: §b1", "",
            "§eVictim §fwas slain by §eKiller §6D:1234"), this.item.lore());
        assertEquals(1, this.item.setLoreCalls);
        assertEquals(1, this.item.setItemMetaCalls);
        assertEquals(1, this.clock.calls);
        assertEquals(Collections.singletonList(1234L), this.dateFormatter.timestamps);
    }

    @Test
    void secondKillInsertsNewKillLineBeforeLastAndIncrementsCounter() {
        this.hold(this.killer, this.item.item());

        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));
        this.clock.time = 2345L;
        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));

        assertEquals(Arrays.asList("", "§6§lKills§7: §b2", "",
            "§eVictim §fwas slain by §eKiller §6D:2345",
            "§eVictim §fwas slain by §eKiller §6D:1234"), this.item.lore());
        assertEquals(2, this.item.setItemMetaCalls);
        assertEquals(2, this.clock.calls);
        assertEquals(Arrays.asList(1234L, 2345L), this.dateFormatter.timestamps);
    }

    @Test
    void thirdKillPlacesNewLineBeforeBothPreviousLines() {
        this.hold(this.killer, this.item.item());

        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));
        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));
        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));

        assertEquals(Arrays.asList("", "§6§lKills§7: §b3", "",
            "§eVictim §fwas slain by §eKiller §6D:1234",
            "§eVictim §fwas slain by §eKiller §6D:1234",
            "§eVictim §fwas slain by §eKiller §6D:1234"), this.item.lore());
        assertEquals(3, this.item.setItemMetaCalls);
    }

    @Test
    void fourthKillDropsOldestKillLineAndKeepsCounterIncrement() {
        this.hold(this.killer, this.item.item());

        for(int index = 0; index < 4; index++) {
            this.clock.time = 1000L + index;
            this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));
        }

        assertEquals(Arrays.asList("", "§6§lKills§7: §b4", "",
            "§eVictim §fwas slain by §eKiller §6D:1003",
            "§eVictim §fwas slain by §eKiller §6D:1002",
            "§eVictim §fwas slain by §eKiller §6D:1001"), this.item.lore());
    }

    @Test
    void disabledOrUntrackedItemDoesNotTouchLoreOrClock() {
        this.settings.enabled = false;
        this.hold(this.killer, this.item.item());
        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));
        assertEquals(0, this.item.setLoreCalls);
        assertEquals(0, this.clock.calls);

        this.settings.enabled = true;
        this.settings.trackingItems = new ArrayList<>(Arrays.asList("IRON_SWORD"));
        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));
        assertEquals(0, this.item.setLoreCalls);
        assertEquals(0, this.clock.calls);
    }

    @Test
    void nullOrSameKillerOrEmptyHandDoesNothing() {
        this.hold(this.killer, this.item.item());
        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, null));

        Player same = this.victim.asPlayer();
        PlayerDeathEvent selfEvent = new PlayerDeathEvent(same, new ArrayList<>(), 0, "died");
        when(same.getKiller()).thenReturn(same);
        this.service.onPlayerDeathEvent(selfEvent);

        this.hold(this.killer, null);
        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));
        MutableMetaItem air = new MutableMetaItem(Material.AIR, null);
        this.hold(this.killer, air.item());
        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));

        assertEquals(0, this.item.setLoreCalls);
        assertEquals(0, air.setLoreCalls);
        assertEquals(0, this.clock.calls);
    }

    @Test
    void existingLoreWithoutKillsLineResetstoFreshStattrakLore() {
        this.item.lore(Arrays.asList("existing line", "§6§lKills§7: §bnot a number"));
        this.hold(this.killer, this.item.item());

        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));

        assertEquals(Arrays.asList("", "§6§lKills§7: §b1", "",
            "§eVictim §fwas slain by §eKiller §6D:1234"), this.item.lore());
    }

    @Test
    void killLineReplacementOrderIsPlayerThenKillerThenDate() {
        this.settings.killString = "<player>|<killer>|<date>";
        this.victim = new TestStattrakPlayer("V<killer>");
        this.killer = new TestStattrakPlayer("K<date>");
        this.hold(this.killer, this.item.item());

        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));

        assertEquals("VKD:1234|KD:1234|D:1234", this.item.lore().get(3));
    }

    @Test
    void settingsAndDateOutputAreReadLiveOnEachKill() {
        this.hold(this.killer, this.item.item());
        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));
        this.item.lore(null);
        this.settings.killsFormat = "§cCustom <kills>";
        this.settings.killString = "§a<killer> killed <player> §7<date>";
        this.clock.time = 9999L;
        this.dateFormatter.prefix = "X:";

        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));

        assertEquals(Arrays.asList("", "§cCustom 1", "",
            "§aKiller killed Victim §7X:9999"), this.item.lore());
        assertEquals(Arrays.asList(1234L, 9999L), this.dateFormatter.timestamps);
    }

    @Test
    void dateFormatterAndClockAreEvaluatedEvenIfKillStringHasNoDatePlaceholder() {
        this.settings.killString = "§e<player> killed by <killer>";
        this.hold(this.killer, this.item.item());

        this.service.onPlayerDeathEvent(this.deathEvent(this.victim, this.killer.asPlayer()));

        assertEquals("§eVictim killed by Killer", this.item.lore().get(3));
        assertEquals(1, this.clock.calls);
        assertEquals(Collections.singletonList(1234L), this.dateFormatter.timestamps);
    }

    @Test
    void eventAnnotationMatchesLegacy() throws Exception {
        Method method = StattrakService.class.getMethod("onPlayerDeathEvent", PlayerDeathEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);
        assertEquals(false, annotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, annotation.priority());
    }
}
