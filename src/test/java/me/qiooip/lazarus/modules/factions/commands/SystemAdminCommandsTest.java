package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.factions.enums.ChatType;
import me.qiooip.lazarus.factions.type.KothFaction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SpawnFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import org.bukkit.ChatColor;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SystemAdminCommandsTest extends CommandsTestBase {

    @Test
    void abilitiesRequiresArgumentExistingSystemAndToggles() {
        CommandsTestSupport.Actor console = this.support.console();
        this.run("abilities", console);
        assertEquals(Collections.singletonList("PF" + this.support.messages.factionsAbilitiesUsage),
            console.messages);

        console.messages.clear();
        this.run("abilities", console, "Missing");
        assertEquals(Collections.singletonList("PF" + this.support.messages.factionsFactionDoesntExist),
            console.messages);

        PlayerFaction playerFaction = this.playerFaction("Team");
        console.messages.clear();
        this.run("abilities", console, "Team");
        assertEquals(Collections.singletonList("PF" + this.support.messages.factionsAbilitiesNotSystemFaction),
            console.messages);

        SystemFaction system = this.systemFaction("Spawn");
        assertTrue(system.isAbilities());
        this.support.messages.factionsAbilitiesDisabled = "disabled <faction>";
        this.support.messages.factionsAbilitiesEnabled = "enabled <faction>";
        console.messages.clear();
        this.run("abilities", console, "Spawn");
        assertFalse(system.isAbilities());
        assertEquals(Collections.singletonList("PFdisabled " + system.getDisplayName(console.sender())),
            console.messages);

        console.messages.clear();
        this.run("abilities", console, "Spawn");
        assertTrue(system.isAbilities());
        assertEquals(Collections.singletonList("PFenabled " + system.getDisplayName(console.sender())),
            console.messages);
    }

    @Test
    void colorValidatesUsageFactionAndColorAndUpdatesKoth() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsColorUsage = "color-usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsColorNotSystemFaction = "not-system";
        this.support.messages.factionsColorDoesntExist = "bad-color <color>";
        this.support.messages.factionsColorChanged = "changed <faction>|<color>";

        this.run("color", console);
        assertEquals(Collections.singletonList("PFcolor-usage"), console.messages);

        console.messages.clear();
        this.run("color", console, "Missing", "&c");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);

        this.playerFaction("Team");
        console.messages.clear();
        this.run("color", console, "Team", "&c");
        assertEquals(Collections.singletonList("PFnot-system"), console.messages);

        SystemFaction system = this.systemFaction("Spawn");
        console.messages.clear();
        this.run("color", console, "Spawn", "&z");
        assertEquals(Collections.singletonList("PFbad-color &z"), console.messages);

        console.messages.clear();
        this.run("color", console, "Spawn", "&c&");
        assertEquals(Collections.singletonList("PFbad-color &c&"), console.messages);

        console.messages.clear();
        this.run("color", console, "Spawn", "&c");
        assertEquals("§c", system.getColor());
        assertEquals(Collections.singletonList("PFchanged §bSpawn|§cSpawn"), console.messages);

        KothFaction koth = new KothFaction("KoTH");
        this.support.api.putFaction(koth);
        console.messages.clear();
        this.run("color", console, "KoTH", "&4&l");
        assertEquals("§4§l", koth.getColor());
        assertEquals(Collections.singletonList("KoTH"), this.support.koth.setupCalls);
        assertEquals(Collections.singletonList("PFchanged §9§lKoTH|§4§lKoTH"), console.messages);
    }

    @Test
    void deathbanTogglesSystemDeathbanFlag() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsDeathbanUsage = "usage";
        this.support.messages.factionsDeathbanNotSystemFaction = "not-system";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsDeathbanChanged = "db <faction>|<deathban>";

        this.run("deathban", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        this.playerFaction("Team");
        console.messages.clear();
        this.run("deathban", console, "Team");
        assertEquals(Collections.singletonList("PFnot-system"), console.messages);

        SystemFaction system = this.systemFaction("Spawn");
        assertTrue(system.isDeathban());
        console.messages.clear();
        this.run("deathban", console, "Spawn");
        assertFalse(system.isDeathban());
        assertEquals(Collections.singletonList("PFdb §bSpawn|" + ChatColor.GREEN + "Non-Deathban"),
            console.messages);

        console.messages.clear();
        this.run("deathban", console, "Spawn");
        assertTrue(system.isDeathban());
        assertEquals(Collections.singletonList("PFdb §bSpawn|" + ChatColor.RED + "Deathban"),
            console.messages);

        console.messages.clear();
        this.run("deathban", console, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);
    }

    @Test
    void enderpearlsTogglesAndReportsEnabledDisabled() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsEnderpearlsUsage = "usage";
        this.support.messages.factionsEnderpearlsNotSystemFaction = "not-system";
        this.support.messages.factionsEnderpearlsEnabled = "on <faction>";
        this.support.messages.factionsEnderpearlsDisabled = "off <faction>";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";

        this.run("enderpearls", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        SystemFaction system = this.systemFaction("Spawn");
        assertTrue(system.isEnderpearls());
        console.messages.clear();
        this.run("enderpearls", console, "Spawn");
        assertFalse(system.isEnderpearls());
        assertEquals(Collections.singletonList("PFoff §bSpawn"), console.messages);

        console.messages.clear();
        this.run("enderpearl", console, "Spawn");
        assertTrue(system.isEnderpearls());
        assertEquals(Collections.singletonList("PFon §bSpawn"), console.messages);

        this.playerFaction("Team");
        console.messages.clear();
        this.run("ep", console, "Team");
        assertEquals(Collections.singletonList("PFnot-system"), console.messages);

        console.messages.clear();
        this.run("ep", console, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);
    }

    @Test
    void safezoneTogglesAndPrintsColoredBoolean() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsSafezoneUsage = "usage";
        this.support.messages.factionsSafezoneNotSystemFaction = "not-system";
        this.support.messages.factionsSafezoneChanged = "safe <faction>|<safezone>";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";

        this.run("safezone", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction team = this.playerFaction("Team");
        console.messages.clear();
        this.run("safezone", console, "Team");
        assertEquals(Collections.singletonList("PFnot-system"), console.messages);

        SystemFaction system = this.systemFaction("Spawn");
        assertFalse(system.isSafezone());
        console.messages.clear();
        this.run("safezone", console, "Spawn");
        assertTrue(system.isSafezone());
        assertEquals(Collections.singletonList("PFsafe §bSpawn|" + ChatColor.GREEN + "true"),
            console.messages);

        console.messages.clear();
        this.run("safezone", console, "Spawn");
        assertFalse(system.isSafezone());
        assertEquals(Collections.singletonList("PFsafe §bSpawn|" + ChatColor.RED + "false"),
            console.messages);

        console.messages.clear();
        this.run("safezone", console, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);
    }

    @Test
    void systemCreateRequiresNameUniquenessAndReportsResult() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsSystemCreateUsage = "usage";
        this.support.messages.factionsFactionAlreadyExists = "exists <name>";
        this.support.messages.factionsSystemCreated = "created <name>";

        this.run("systemcreate", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        this.systemFaction("Existing");
        console.messages.clear();
        this.run("systemcreate", console, "Existing");
        assertEquals(Collections.singletonList("PFexists Existing"), console.messages);
        assertTrue(this.support.api.createdSystemCalls.isEmpty());

        console.messages.clear();
        this.run("systemcreate", console, "NewOne");
        assertTrue(this.support.api.createdSystemCalls.contains("NewOne:DEFAULT:Console"));
        assertTrue(console.messages.isEmpty());

        this.support.api.systemFactionResult = new SystemFaction("NewOne");
        console.messages.clear();
        this.run("systemcreate", console, "NewOne");
        assertEquals(Collections.singletonList("PFcreated NewOne"), console.messages);
    }

    @Test
    void systemListFiltersSortsAndFormatsSystemFactions() {
        CommandsTestSupport.Actor console = this.support.console();
        new KothFaction("Koth");
        new SpawnFaction();
        new SystemFaction("Alpha");
        this.playerFaction("Team");
        this.support.api.factions.clear();
        this.support.api.factionNames.clear();
        KothFaction koth = new KothFaction("Koth");
        SpawnFaction spawn = new SpawnFaction();
        SystemFaction alpha = new SystemFaction("Alpha");
        PlayerFaction team = this.playerFaction("Team");
        this.support.api.putFaction(koth);
        this.support.api.putFaction(spawn);
        this.support.api.putFaction(alpha);
        this.support.api.putFaction(team);
        this.support.messages.factionsSystemListHeader = Collections.singletonList("HEADER <count>");
        this.support.messages.factionsSystemListFactionFormat = "ROW <number> <name>";
        this.support.messages.factionsSystemListFooter = "FOOTER";

        this.run("systemlist", console);

        assertEquals(Arrays.asList("HEADER 3", "ROW 1 §9§lKoth", "ROW 2 §aSpawn", "ROW 3 §bAlpha",
            "FOOTER"), console.messages);
    }

    @Test
    void systemRenameValidatesTargetTypeAndRenames() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsSystemRenameUsage = "usage";
        this.support.messages.factionsSystemRenameNotSystemFaction = "not-system";
        this.support.messages.factionsSystemRenameCannotRenameThisType = "cannot-type";
        this.support.messages.factionsSystemRenameSameName = "same <name>";
        this.support.messages.factionsFactionAlreadyExists = "exists <name>";
        this.support.messages.factionsSystemRenamed = "renamed <faction>|<name>";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";

        this.run("systemrename", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        this.run("systemrename", console, "Missing", "New");
        assertEquals(Arrays.asList("PFusage", "PFmissing Missing"), console.messages);

        PlayerFaction team = this.playerFaction("Team");
        console.messages.clear();
        this.run("systemrename", console, "Team", "New");
        assertEquals(Collections.singletonList("PFnot-system"), console.messages);

        this.systemFaction("KothType");
        this.support.api.factions.clear();
        this.support.api.factionNames.clear();
        KothFaction koth = new KothFaction("KothType");
        this.support.api.putFaction(koth);
        console.messages.clear();
        this.run("systemrename", console, "KothType", "New");
        assertEquals(Collections.singletonList("PFcannot-type"), console.messages);

        SystemFaction system = new SystemFaction("Sys");
        SystemFaction other = new SystemFaction("Other");
        this.support.api.factions.clear();
        this.support.api.factionNames.clear();
        this.support.api.putFaction(system);
        this.support.api.putFaction(other);
        console.messages.clear();
        this.run("systemrename", console, "Sys", "sys");
        assertEquals(Collections.singletonList("PFsame sys"), console.messages);

        console.messages.clear();
        this.run("systemrename", console, "Sys", "Other");
        assertEquals(Collections.singletonList("PFexists Other"), console.messages);

        this.bukkitPluginManagerAllowRename();
        console.messages.clear();
        this.run("systemrename", console, "Sys", "Renamed");
        assertEquals("Renamed", system.getName());
        assertEquals(Collections.singletonList("PFrenamed §bSys|§bRenamed"), console.messages);
    }

    private void bukkitPluginManagerAllowRename() {
        this.support.bukkit.beforeDispatch = event -> { };
    }

    @Test
    void removeRejectsUsageMissingAndUnsupportedTypesAndDisbands() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsRemoveUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsRemoveCannotRemoveThisType = "cannot-remove";
        this.support.messages.factionsRemovedSender = "removed <faction>";
        this.support.messages.factionsRemovedFaction = "removed-player <player>";

        this.run("remove", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        console.messages.clear();
        this.run("remove", console, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);

        KothFaction koth = new KothFaction("Koth");
        this.support.api.putFaction(koth);
        console.messages.clear();
        this.run("remove", console, "Koth");
        assertEquals(Collections.singletonList("PFcannot-remove"), console.messages);

        SystemFaction system = this.systemFaction("Spawn");
        this.support.api.disbandByUuidResult = false;
        console.messages.clear();
        this.run("remove", console, "Spawn");
        assertTrue(console.messages.isEmpty());

        this.support.api.disbandByUuidResult = true;
        console.messages.clear();
        this.run("remove", console, "Spawn");
        assertEquals(Collections.singletonList("PFremoved §bSpawn"), console.messages);

        PlayerFaction team = this.playerFaction("Team");
        console.messages.clear();
        this.run("remove", console, "Team");
        assertEquals(Collections.singletonList("PFremoved Team"), console.messages);
        assertEquals(Collections.singletonList("PFremoved-player Console"), this.messagesOf(team));

        this.support.api.disbandByUuidResult = false;
        PlayerFaction other = this.playerFaction("Other");
        console.messages.clear();
        this.run("remove", console, "Other");
        assertTrue(console.messages.isEmpty());
        assertTrue(this.messagesOf(other).isEmpty());

        PlayerFaction mockFaction = mock(PlayerFaction.class);
        when(mockFaction.getId()).thenReturn(java.util.UUID.randomUUID());
        when(mockFaction.getName()).thenReturn("Mock");
        when(mockFaction.getDisplayName(console.sender())).thenReturn("Mock");
        this.support.api.putFaction(mockFaction);
        this.support.api.disbandByUuidResult = true;
        console.messages.clear();
        this.run("remove", console, "Mock");
        assertEquals(Collections.singletonList("PFremoved Mock"), console.messages);
        verify(mockFaction).sendMessage("PFremoved-player Console");
    }
}
