package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeDynamicMessages implements DynamicMessages {

    public String prefix = "P";
    public String spawnerPlaceNether = "place-nether";
    public String spawnerPlaceEnd = "place-end";
    public String spawnerBreakNether = "break-nether";
    public String spawnerBreakEnd = "break-end";
    public String commandsCooldown = "cooldown";
    public String playerAlreadyOnline = "already-online";
    public String joinFullServerMessage = "full";
    public List<String> joinWelcomeMessage = new ArrayList<>(Arrays.asList("hi <rankPrefix><player>", "second"));
    public String staffJoinMessage = "join <player>";
    public String staffQuitMessage = "quit <player>";

    @Override public String prefix() { return this.prefix; }
    @Override public String spawnerPlaceNether() { return this.spawnerPlaceNether; }
    @Override public String spawnerPlaceEnd() { return this.spawnerPlaceEnd; }
    @Override public String spawnerBreakNether() { return this.spawnerBreakNether; }
    @Override public String spawnerBreakEnd() { return this.spawnerBreakEnd; }
    @Override public String commandsCooldown() { return this.commandsCooldown; }
    @Override public String playerAlreadyOnline() { return this.playerAlreadyOnline; }
    @Override public String joinFullServerMessage() { return this.joinFullServerMessage; }
    @Override public List<String> joinWelcomeMessage() { return this.joinWelcomeMessage; }
    @Override public String staffJoinMessage() { return this.staffJoinMessage; }
    @Override public String staffQuitMessage() { return this.staffQuitMessage; }
}
