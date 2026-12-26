package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakePvpProtMessages implements PvpProtMessages {

    public String prefix = "P";
    public String factionPrefix = "F";
    public String pvpDenyVictim = "deny-victim";
    public String pvpDenyAttacker = "deny-attacker <name>";
    public String itemDenyMessage = "item-deny <item>";
    public String endPortalTeleportDeny = "end-deny";
    public String denyTeleport = "deny-teleport";
    public String teleportDueToClaim = "teleport-claim";
    public String eotwPvpTimerDisabled = "eotw-off";
    public String noPermission = "no-perm";
    public String forPlayersOnly = "players-only";
    public String commandProtectionDisabled = "prot-off";
    public String commandNotActive = "not-active";
    public String commandTimeStatus = "time <time>";
    public List<String> commandUsage = new ArrayList<>(Arrays.asList("pvp1", "pvp2"));

    @Override public String prefix() { return this.prefix; }
    @Override public String factionPrefix() { return this.factionPrefix; }
    @Override public String pvpDenyVictim() { return this.pvpDenyVictim; }
    @Override public String pvpDenyAttacker() { return this.pvpDenyAttacker; }
    @Override public String itemDenyMessage() { return this.itemDenyMessage; }
    @Override public String endPortalTeleportDeny() { return this.endPortalTeleportDeny; }
    @Override public String denyTeleport() { return this.denyTeleport; }
    @Override public String teleportDueToClaim() { return this.teleportDueToClaim; }
    @Override public String eotwPvpTimerDisabled() { return this.eotwPvpTimerDisabled; }
    @Override public String noPermission() { return this.noPermission; }
    @Override public String forPlayersOnly() { return this.forPlayersOnly; }
    @Override public String commandProtectionDisabled() { return this.commandProtectionDisabled; }
    @Override public String commandNotActive() { return this.commandNotActive; }
    @Override public String commandTimeStatus() { return this.commandTimeStatus; }
    @Override public List<String> commandUsage() { return this.commandUsage; }
}
