package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeSotwMessages implements SotwMessages {

    public String prefix = "P";
    public String kitPrefix = "K";
    public String started = "started <time>";
    public String ended = "ended";
    public String notRunning = "not-running";
    public String alreadyRunning = "already-running";
    public String enabled = "enabled";
    public String alreadyEnabled = "already-enabled";
    public String voidFix = "void-fix";
    public String timeStatus = "time <time>";
    public String hidePlayersEnabled = "hide-on";
    public String hidePlayersDisabled = "hide-off";
    public List<String> adminUsage = new ArrayList<>(Arrays.asList("admin1", "admin2"));
    public List<String> playerUsage = new ArrayList<>(Arrays.asList("player1", "player2"));
    public String noPermission = "no-perm";
    public String forPlayersOnly = "players-only";
    public String invalidDuration = "invalid-duration";

    @Override public String prefix() { return this.prefix; }
    @Override public String kitPrefix() { return this.kitPrefix; }
    @Override public String started() { return this.started; }
    @Override public String ended() { return this.ended; }
    @Override public String notRunning() { return this.notRunning; }
    @Override public String alreadyRunning() { return this.alreadyRunning; }
    @Override public String enabled() { return this.enabled; }
    @Override public String alreadyEnabled() { return this.alreadyEnabled; }
    @Override public String voidFix() { return this.voidFix; }
    @Override public String timeStatus() { return this.timeStatus; }
    @Override public String hidePlayersEnabled() { return this.hidePlayersEnabled; }
    @Override public String hidePlayersDisabled() { return this.hidePlayersDisabled; }
    @Override public List<String> adminUsage() { return this.adminUsage; }
    @Override public List<String> playerUsage() { return this.playerUsage; }
    @Override public String noPermission() { return this.noPermission; }
    @Override public String forPlayersOnly() { return this.forPlayersOnly; }
    @Override public String invalidDuration() { return this.invalidDuration; }
}
