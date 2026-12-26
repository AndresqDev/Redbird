package me.qiooip.lazarus.modules.lunarclient.bukkit;

import me.qiooip.lazarus.modules.lunarclient.api.LunarModOption;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRule;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRuleEntry;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPackets;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarSettings;
import me.qiooip.lazarus.modules.lunarclient.support.TestPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LunarClientServiceTest {

    private FakeLunarSettings settings;
    private FakeLunarPackets packets;
    private LunarClientService service;

    @BeforeEach
    void setUp() {
        this.settings = new FakeLunarSettings();
        this.packets = new FakeLunarPackets();
        this.service = new LunarClientService(this.settings, this.packets);
    }

    @Test
    void initializeParsesRulesSkippingUnknownKeysAndBuildsDisabledModSettings() {
        this.settings.serverRules.addAll(Arrays.asList(
            new LunarServerRuleEntry("MINIMAP_STATUS", "NEUTRAL"),
            new LunarServerRuleEntry("LEGACY_ENCHANTING", true),
            new LunarServerRuleEntry("UNKNOWN_RULE", "X"),
            new LunarServerRuleEntry("COMPETITIVE_GAME", false)
        ));
        this.settings.forceDisabledMods.addAll(Arrays.asList("skyblockAddons", "another", "skyblockAddons"));

        this.service.initialize();

        assertEquals(3, this.service.getServerRules().size());
        Map<LunarServerRule, LunarClientService.ServerRulePacket> rules = new HashMap<>();
        for(LunarClientService.ServerRulePacket packet : this.service.getServerRules()) {
            rules.put(packet.getRule(), packet);
        }
        assertTrue(rules.get(LunarServerRule.MINIMAP_STATUS).isString());
        assertEquals("NEUTRAL", rules.get(LunarServerRule.MINIMAP_STATUS).getStringValue());
        assertFalse(rules.get(LunarServerRule.LEGACY_ENCHANTING).isString());
        assertTrue(rules.get(LunarServerRule.LEGACY_ENCHANTING).getBooleanValue());
        assertFalse(rules.get(LunarServerRule.COMPETITIVE_GAME).isString());
        assertFalse(rules.get(LunarServerRule.COMPETITIVE_GAME).getBooleanValue());

        Map<String, LunarModOption> options = this.service.getModSettings().getOptions();
        assertEquals(2, options.size());
        assertFalse(options.get("skyblockAddons").isEnabled());
        assertFalse(options.get("another").isEnabled());
        assertTrue(options.get("skyblockAddons").getProperties().isEmpty());
    }

    @Test
    void registerAddsPlayerSendsRulesAndStoredModsAndUnregisterRemoves() {
        this.settings.serverRules.add(new LunarServerRuleEntry("MINIMAP_STATUS", "NEUTRAL"));
        this.settings.serverRules.add(new LunarServerRuleEntry("SERVER_HANDLES_WAYPOINTS", true));
        this.settings.forceDisabledMods.add("skyblockAddons");
        this.service.initialize();
        TestPlayer player = new TestPlayer("Player");

        this.service.onPlayerRegister(player.asPlayer());

        assertTrue(this.service.isOnLunarClient(player.getUniqueId()));
        assertTrue(this.service.isOnLunarClient(player.asPlayer()));
        assertTrue(this.service.getPlayers().contains(player.getUniqueId()));
        assertEquals(2, this.packets.serverRules.size());
        assertEquals(LunarServerRule.MINIMAP_STATUS, this.packets.serverRules.get(0).rule);
        assertTrue(this.packets.serverRules.get(0).string);
        assertEquals("NEUTRAL", this.packets.serverRules.get(0).stringValue);
        assertEquals(LunarServerRule.SERVER_HANDLES_WAYPOINTS, this.packets.serverRules.get(1).rule);
        assertFalse(this.packets.serverRules.get(1).string);
        assertTrue(this.packets.serverRules.get(1).booleanValue);
        assertEquals(1, this.packets.modSettings.size());
        assertEquals(Collections.singleton("skyblockAddons"),
            this.packets.modSettings.get(0).settings.getOptions().keySet());

        this.service.onPlayerUnregister(player.asPlayer());

        assertFalse(this.service.isOnLunarClient(player.getUniqueId()));
        assertTrue(this.service.getPlayers().isEmpty());
    }

    @Test
    void modSendCheckReadsLiveFlagWhilePacketUsesStartupSnapshot() {
        this.service.initialize();
        TestPlayer player = new TestPlayer("Player");
        this.service.onPlayerRegister(player.asPlayer());

        assertTrue(this.packets.modSettings.isEmpty());

        this.settings.forceDisabledMods.add("lateMod");
        this.service.onPlayerRegister(player.asPlayer());

        assertEquals(1, this.packets.modSettings.size());
        assertTrue(this.packets.modSettings.get(0).settings.getOptions().isEmpty());
        assertNotNull(this.packets.modSettings.get(0).settings);

        this.settings.forceDisabledMods.clear();
        this.service.onPlayerRegister(player.asPlayer());

        assertEquals(1, this.packets.modSettings.size());
    }

    @Test
    void staffModeToggleReadsFlagLiveAndDispatchesEnableOrDisable() {
        this.service.initialize();
        TestPlayer player = new TestPlayer("Staff");

        this.settings.staffModulesEnabled = false;
        this.service.onStaffModeToggle(player.asPlayer(), true);
        assertTrue(this.packets.staffEnabled.isEmpty());
        assertTrue(this.packets.staffDisabled.isEmpty());

        this.settings.staffModulesEnabled = true;
        this.service.onStaffModeToggle(player.asPlayer(), true);
        this.service.onStaffModeToggle(player.asPlayer(), false);

        assertEquals(Collections.singletonList(player.asPlayer()), this.packets.staffEnabled);
        assertEquals(Collections.singletonList(player.asPlayer()), this.packets.staffDisabled);
        assertEquals(3, this.settings.staffFlagCalls);
    }

    @Test
    void disableClearsPlayersWithoutTouchingRulesOrMods() {
        this.settings.serverRules.add(new LunarServerRuleEntry("MINIMAP_STATUS", "NEUTRAL"));
        this.service.initialize();
        TestPlayer player = new TestPlayer("Player");
        this.service.onPlayerRegister(player.asPlayer());

        this.service.disable();

        assertTrue(this.service.getPlayers().isEmpty());
        assertFalse(this.service.isOnLunarClient(player.getUniqueId()));
        this.packets.clear();

        this.service.onPlayerRegister(player.asPlayer());

        assertEquals(1, this.packets.serverRules.size());
    }
}
