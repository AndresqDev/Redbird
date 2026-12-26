package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FactionsCommandHandlerTest {

    @Test
    void registersAllSubCommandsInLegacyOrder() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            FactionsCommandHandler handler = support.handler();
            List<String> names = Arrays.asList(
                "abilities", "adddtr", "chatspy", "claimfor", "clearclaims", "color", "deathban",
                "enderpearls", "forcedemote", "forcejoin", "forcekick", "forceleader", "forcepromote",
                "forcerename", "removeclaim", "remove", "removedtr", "safezone", "save", "setbalance",
                "setdtr", "setfreeze", "setkills", "setlives", "setpoints", "systemcreate", "systemlist",
                "systemrename", "thaw", "tphere", "ally", "announcement", "autorevive", "balance", "chat",
                "claimchunk", "claim", "create", "demote", "deposit", "disband", "focus", "friendlyfire",
                "help", "home", "invite", "join", "kick", "leader", "leave", "list", "lives", "livesdeposit",
                "livesrevive", "liveswithdraw", "map", "open", "promote", "rally", "removerally", "rename",
                "sethome", "show", "stuck", "top", "unally", "unclaimall", "unclaim", "unfocus", "uninvite",
                "withdraw");
            assertEquals(71, handler.subCommands().size());
            for(int index = 0; index < names.size(); index++) {
                assertEquals(names.get(index), handler.subCommands().get(index).getName());
            }
        }
    }

    @Test
    void subCommandMetadataMatchesLegacyAliasesPermissionsPlayersOnlyAndAsync() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            FactionsCommandHandler handler = support.handler();

            FactionSubCommand abilities = handler.getSubCommand("ability");
            assertEquals("abilities", abilities.getName());
            assertEquals(Collections.singletonList("ability"), abilities.getAliases());
            assertEquals("lazarus.factions.abilities", abilities.getPermission());
            assertEquals(false, abilities.isForPlayersOnly());
            assertEquals(false, abilities.isExecuteAsync());

            FactionSubCommand claimFor = handler.getSubCommand("claimfor");
            assertEquals(true, claimFor.isForPlayersOnly());
            assertEquals("lazarus.factions.claimfor", claimFor.getPermission());
            assertEquals(false, claimFor.isExecuteAsync());

            FactionSubCommand forceKick = handler.getSubCommand("forcekick");
            assertEquals("lazarus.factions.forcekick", forceKick.getPermission());
            assertEquals(true, forceKick.isExecuteAsync());
            assertEquals(false, forceKick.isForPlayersOnly());

            FactionSubCommand chat = handler.getSubCommand("c");
            assertEquals("chat", chat.getName());
            assertEquals(true, chat.isForPlayersOnly());
            assertEquals(null, chat.getPermission());
            assertEquals(false, chat.isExecuteAsync());

            FactionSubCommand show = handler.getSubCommand("who");
            assertEquals("show", show.getName());
            assertEquals(Arrays.asList("who", "i", "info"), show.getAliases());
            assertEquals(true, show.isExecuteAsync());
            assertEquals(false, show.isForPlayersOnly());

            for(String async : Arrays.asList("save", "forcedemote", "forcekick", "forceleader", "forcepromote",
                "invite", "demote", "kick", "leader", "list", "livesrevive", "map", "promote", "show", "top")) {
                assertEquals(true, handler.getSubCommand(async).isExecuteAsync(), async);
            }
            assertEquals(true, handler.getSubCommand("tphere").isForPlayersOnly());
            assertEquals(true, handler.getSubCommand("help").isForPlayersOnly() == false);
            assertEquals("tphere", handler.getSubCommand("teleporthere").getName());
            assertEquals("removerally", handler.getSubCommand("removerally").getName());
            assertEquals("uninvite", handler.getSubCommand("uninv").getName());
            assertNull(handler.getSubCommand("t"));
        }
    }

    @Test
    void noArgumentsPrintsFirstHelpPage() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            support.messages.factionsHelpPages.put(1, Arrays.asList("line-a", "line-b"));
            CommandsTestSupport.Actor actor = support.console();

            assertTrue(support.handler().execute(actor.sender(), "faction", new String[0]));
            assertEquals(Arrays.asList("line-a", "line-b"), actor.messages);
        }
    }

    @Test
    void unknownSubCommandUsesPrefixAndRawArgument() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            support.messages.factionPrefix = "PFX";
            support.messages.commandsCommandNotFound = "unknown <command>";
            CommandsTestSupport.Actor actor = support.console();

            assertTrue(support.handler().execute(actor.sender(), "faction", new String[] { "MiSsInG", "x" }));
            assertEquals(Collections.singletonList("PFXunknown MiSsInG"), actor.messages);
        }
    }

    @Test
    void playerOnlyGuardRunsBeforePermissionCheckAndOnlyBlocksConsoleSender() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            support.messages.factionPrefix = "PFX";
            support.messages.commandsForPlayersOnly = "players-only";
            support.messages.commandsNoPermission = "no-perm";
            support.messages.factionsNotInFactionSelf = "not-in";
            CommandsTestSupport.Actor console = support.console();

            support.handler().execute(console.sender(), "faction", new String[] { "claim" });
            assertEquals(Collections.singletonList("PFXplayers-only"), console.messages);

            CommandsTestSupport.Actor player = support.player("Player");
            support.handler().execute(player.sender(), "faction", new String[] { "claim" });
            assertEquals(Collections.singletonList("PFXnot-in"), player.messages);

            support.handler().execute(player.sender(), "faction", new String[] { "help", "not-a-number" });
            assertEquals(Arrays.asList("PFXnot-in", "PFXcommandsInvalidNumber"), player.messages);
        }
    }

    @Test
    void permissionDeniedShowsNoPermissionAndDoesNotRun() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            support.messages.factionPrefix = "PFX";
            support.messages.commandsNoPermission = "nope";
            CommandsTestSupport.Actor console = support.console();

            support.handler().execute(console.sender(), "faction", new String[] { "adddtr", "F", "1" });
            assertEquals(Collections.singletonList("PFXnope"), console.messages);
            assertTrue(support.timers.calls.isEmpty());
        }
    }

    @Test
    void syncSubCommandReceivesArgumentsWithoutSubCommandName() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            support.messages.commandsInvalidNumber = "bad-number";
            CommandsTestSupport.Actor console = support.console();
            console.grant("lazarus.factions.setbalance");
            me.qiooip.lazarus.factions.type.PlayerFaction faction = org.mockito.Mockito.mock(
                me.qiooip.lazarus.factions.type.PlayerFaction.class);
            org.mockito.Mockito.when(faction.getId()).thenReturn(java.util.UUID.randomUUID());
            org.mockito.Mockito.when(faction.getName()).thenReturn("Faction");
            org.mockito.Mockito.when(faction.getDisplayName(console.sender())).thenReturn("Faction");
            support.api.putFaction(faction);

            support.handler().execute(console.sender(), "faction", new String[] { "setbalance", "Faction", "abc" });

            assertEquals(Collections.singletonList("PFbad-number"), console.messages);
            assertTrue(support.async.tasks.isEmpty());
        }
    }

    @Test
    void asyncSubCommandIsQueuedAndRunsLater() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            CommandsTestSupport.Actor console = support.console();
            console.grant("lazarus.factions.save");

            support.handler().execute(console.sender(), "faction", new String[] { "save" });

            assertEquals(1, support.async.tasks.size());
            assertTrue(support.log.messages.isEmpty());
            support.async.runAll();
            assertEquals(2, support.log.messages.size());
            assertEquals("&3===&b=============================================&3===",
                support.log.messages.get(0));
        }
    }

    @Test
    void disabledSubCommandsAreSkippedFromDispatchAndTab() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            support.settings.disabledFactionSubcommands.addAll(Arrays.asList("save", "create", "help"));
            FactionsCommandHandler handler = support.handler();

            assertEquals(68, handler.subCommands().size());
            assertNull(handler.getSubCommand("save"));
            assertNull(handler.getSubCommand("new"));
            assertNull(handler.getSubCommand("help"));

            CommandsTestSupport.Actor player = support.player("Player");
            List<String> completions = handler.tabComplete(player.sender(), "faction", new String[] { "c" });
            assertEquals(Arrays.asList("chat", "claimchunk", "claim"), completions);

            support.messages.commandsCommandNotFound = "unknown <command>";
            handler.execute(player.sender(), "faction", new String[] { "save" });
            assertEquals(Collections.singletonList("PFunknown save"), player.messages);
            assertEquals(68, handler.subCommands().size());
        }
    }

    @Test
    void tabCompleteFiltersByPrefixPermissionAndOnlyHandlesSingleArgument() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            FactionsCommandHandler handler = support.handler();
            CommandsTestSupport.Actor player = support.player("Player");

            assertNull(handler.tabComplete(player.sender(), "faction", new String[0]));
            assertNull(handler.tabComplete(player.sender(), "faction", new String[] { "a", "b" }));

            assertEquals(Arrays.asList("claimchunk", "claim"),
                handler.tabComplete(player.sender(), "faction", new String[] { "cl" }));
            assertEquals(Collections.singletonList("help"),
                handler.tabComplete(player.sender(), "faction", new String[] { "HE" }));

            player.grant("lazarus.factions.claimfor");
            player.grant("lazarus.factions.clearclaims");
            assertEquals(Arrays.asList("claimfor", "clearclaims", "claimchunk", "claim"),
                handler.tabComplete(player.sender(), "faction", new String[] { "cl" }));

            player.permissions.clear();
            List<String> all = handler.tabComplete(player.sender(), "faction", new String[] { "" });
            assertEquals(41, all.size());
            assertTrue(all.contains("help"));
        }
    }
}
