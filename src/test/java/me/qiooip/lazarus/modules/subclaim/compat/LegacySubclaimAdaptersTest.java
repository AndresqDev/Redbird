package me.qiooip.lazarus.modules.subclaim.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacySubclaimEotw;
import me.qiooip.lazarus.compat.lazarus.LegacySubclaimFactions;
import me.qiooip.lazarus.compat.lazarus.LegacySubclaimMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySubclaimSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.eotw.api.EotwApi;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimRole;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacySubclaimAdaptersTest {

    @Test
    void settingsReadLiveConfig() {
        String oldTitle = Config.SUBCLAIMS_SIGN_TITLE;
        String oldLeader = Config.SUBCLAIMS_LEADER_ONLY;
        String oldCo = Config.SUBCLAIMS_CO_LEADERS_ONLY;
        String oldCaptains = Config.SUBCLAIMS_CAPTAINS_ONLY;
        try {
            Config.SUBCLAIMS_SIGN_TITLE = "[Sub]";
            Config.SUBCLAIMS_LEADER_ONLY = "Lead";
            Config.SUBCLAIMS_CO_LEADERS_ONLY = "Co";
            Config.SUBCLAIMS_CAPTAINS_ONLY = "Cap";
            LegacySubclaimSettings settings = new LegacySubclaimSettings();
            assertEquals("[Sub]", settings.signTitle());
            assertEquals("Lead", settings.leaderOnly());
            assertEquals("Co", settings.coLeadersOnly());
            assertEquals("Cap", settings.captainsOnly());
            Config.SUBCLAIMS_SIGN_TITLE = "Changed";
            assertEquals("Changed", settings.signTitle());
        } finally {
            Config.SUBCLAIMS_SIGN_TITLE = oldTitle;
            Config.SUBCLAIMS_LEADER_ONLY = oldLeader;
            Config.SUBCLAIMS_CO_LEADERS_ONLY = oldCo;
            Config.SUBCLAIMS_CAPTAINS_ONLY = oldCaptains;
        }
    }

    @Test
    void messagesReadLiveLanguageFieldsAndLists() {
        String oldPrefix = Language.PREFIX;
        String oldCreated = Language.SUBCLAIMS_SUCCESSFULLY_CREATED;
        String oldSign = Language.SUBCLAIMS_CAN_NOT_DESTROY_SIGN;
        String oldChest = Language.SUBCLAIMS_CAN_NOT_DESTROY_SUBCLAIM;
        String oldOpen = Language.SUBCLAIMS_CAN_NOT_OPEN;
        String oldClaim = Language.SUBCLAIMS_NOT_IN_OWN_CLAIM;
        String oldExists = Language.SUBCLAIMS_ALREADY_EXISTS;
        String oldLeader = Language.SUBCLAIMS_MUST_BE_LEADER;
        String oldCo = Language.SUBCLAIMS_MUST_BE_CO_LEADER;
        String oldCaptain = Language.SUBCLAIMS_MUST_BE_CAPTAIN;
        String oldFaction = Language.FACTIONS_NOT_IN_FACTION_SELF;
        String oldPerm = Language.COMMANDS_NO_PERMISSION;
        List<String> oldMessage = Language.SUBCLAIM_MESSAGE;
        try {
            Language.PREFIX = "LP";
            Language.SUBCLAIMS_SUCCESSFULLY_CREATED = "created";
            Language.SUBCLAIMS_CAN_NOT_DESTROY_SIGN = "sign";
            Language.SUBCLAIMS_CAN_NOT_DESTROY_SUBCLAIM = "chest";
            Language.SUBCLAIMS_CAN_NOT_OPEN = "open";
            Language.SUBCLAIMS_NOT_IN_OWN_CLAIM = "own";
            Language.SUBCLAIMS_ALREADY_EXISTS = "exists";
            Language.SUBCLAIMS_MUST_BE_LEADER = "leader";
            Language.SUBCLAIMS_MUST_BE_CO_LEADER = "coleader";
            Language.SUBCLAIMS_MUST_BE_CAPTAIN = "captain";
            Language.FACTIONS_NOT_IN_FACTION_SELF = "faction";
            Language.COMMANDS_NO_PERMISSION = "perm";
            Language.SUBCLAIM_MESSAGE = Arrays.asList("line1", "line2");
            LegacySubclaimMessages messages = new LegacySubclaimMessages();
            assertEquals("LP", messages.prefix());
            assertEquals("created", messages.successfullyCreated());
            assertEquals("sign", messages.canNotDestroySign());
            assertEquals("chest", messages.canNotDestroySubclaim());
            assertEquals("open", messages.canNotOpen());
            assertEquals("own", messages.notInOwnClaim());
            assertEquals("exists", messages.alreadyExists());
            assertEquals("leader", messages.mustBeLeader());
            assertEquals("coleader", messages.mustBeCoLeader());
            assertEquals("captain", messages.mustBeCaptain());
            assertEquals("faction", messages.notInFaction());
            assertEquals("perm", messages.noPermission());
            assertSame(Language.SUBCLAIM_MESSAGE, messages.commandMessage());
            Language.SUBCLAIMS_MUST_BE_LEADER = "changed";
            assertEquals("changed", messages.mustBeLeader());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.SUBCLAIMS_SUCCESSFULLY_CREATED = oldCreated;
            Language.SUBCLAIMS_CAN_NOT_DESTROY_SIGN = oldSign;
            Language.SUBCLAIMS_CAN_NOT_DESTROY_SUBCLAIM = oldChest;
            Language.SUBCLAIMS_CAN_NOT_OPEN = oldOpen;
            Language.SUBCLAIMS_NOT_IN_OWN_CLAIM = oldClaim;
            Language.SUBCLAIMS_ALREADY_EXISTS = oldExists;
            Language.SUBCLAIMS_MUST_BE_LEADER = oldLeader;
            Language.SUBCLAIMS_MUST_BE_CO_LEADER = oldCo;
            Language.SUBCLAIMS_MUST_BE_CAPTAIN = oldCaptain;
            Language.FACTIONS_NOT_IN_FACTION_SELF = oldFaction;
            Language.COMMANDS_NO_PERMISSION = oldPerm;
            Language.SUBCLAIM_MESSAGE = oldMessage;
        }
    }

    @Test
    void factionsDelegateMembershipClaimRolesAndFactionMessage() throws Exception {
        Field factionsField = FactionsManager.class.getDeclaredField("instance");
        factionsField.setAccessible(true);
        Object oldFactions = factionsField.get(null);
        Field claimField = ClaimManager.class.getDeclaredField("instance");
        claimField.setAccessible(true);
        Object oldClaim = claimField.get(null);
        try {
            FactionsManager manager = mock(FactionsManager.class);
            ClaimManager claims = mock(ClaimManager.class);
            Player player = mock(Player.class);
            PlayerFaction faction = mock(PlayerFaction.class);
            PlayerFaction otherFaction = mock(PlayerFaction.class);
            Block block = mock(Block.class);
            FactionPlayer fplayer = mock(FactionPlayer.class);
            when(manager.getPlayerFaction(player)).thenReturn(faction);
            when(faction.getMember(player)).thenReturn(fplayer);
            when(claims.getFactionAt(block)).thenReturn(faction);
            factionsField.set(null, manager);
            claimField.set(null, claims);
            LegacySubclaimFactions adapter = new LegacySubclaimFactions();

            assertTrue(adapter.hasFaction(player));
            assertTrue(adapter.isSameFactionAt(player, block));
            when(faction.isRaidable()).thenReturn(false, true);
            assertTrue(adapter.isSameNonRaidableFactionAt(player, block));
            assertFalse(adapter.isSameNonRaidableFactionAt(player, block));

            for(Role role : Role.values()) {
                when(fplayer.getRole()).thenReturn(role);
                SubclaimRole expected = role == Role.LEADER ? SubclaimRole.LEADER
                    : role == Role.CO_LEADER ? SubclaimRole.CO_LEADER
                    : role == Role.CAPTAIN ? SubclaimRole.CAPTAIN : SubclaimRole.MEMBER;
                assertEquals(expected, adapter.role(player));
            }
            adapter.sendFactionMessage(player, "hello");
            verify(faction).sendMessage("hello");

            when(manager.getPlayerFaction(player)).thenReturn(null);
            assertFalse(adapter.hasFaction(player));
            assertFalse(adapter.isSameFactionAt(player, block));

            when(manager.getPlayerFaction(player)).thenReturn(faction);
            when(claims.getFactionAt(block)).thenReturn(otherFaction);
            assertFalse(adapter.isSameFactionAt(player, block));
        } finally {
            factionsField.set(null, oldFactions);
            claimField.set(null, oldClaim);
        }
    }

    @Test
    void eotwDelegatesToPluginHandler() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            EotwApi eotw = mock(EotwApi.class);
            when(plugin.getEotwHandler()).thenReturn(eotw);
            when(eotw.isActive()).thenReturn(true, false);
            field.set(null, plugin);
            LegacySubclaimEotw adapter = new LegacySubclaimEotw();
            assertTrue(adapter.isActive());
            assertFalse(adapter.isActive());
            verify(eotw, org.mockito.Mockito.times(2)).isActive();
        } finally {
            field.set(null, old);
        }
    }
}
