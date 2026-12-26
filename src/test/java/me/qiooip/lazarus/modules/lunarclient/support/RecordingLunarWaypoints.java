package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarFaction;
import me.qiooip.lazarus.modules.lunarclient.api.LunarKoth;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypoints;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class RecordingLunarWaypoints implements LunarWaypoints {

    public final List<Call> calls = new ArrayList<>();

    @Override
    public void onFactionDisband(LunarFaction faction) {
        this.calls.add(new Call("faction-disband", faction, null, null, null));
    }

    @Override
    public void onPlayerJoinFaction(Player player) {
        this.calls.add(new Call("player-join", null, player, null, null));
    }

    @Override
    public void onPlayerLeaveFaction(Player player) {
        this.calls.add(new Call("player-leave", null, player, null, null));
    }

    @Override
    public void onFactionFocused(LunarFaction faction) {
        this.calls.add(new Call("faction-focused", faction, null, null, null));
    }

    @Override
    public void onFactionUnfocused(LunarFaction faction) {
        this.calls.add(new Call("faction-unfocused", faction, null, null, null));
    }

    @Override
    public void onFactionSetHome(LunarFaction faction) {
        this.calls.add(new Call("faction-home", faction, null, null, null));
    }

    @Override
    public void onFactionRally(LunarFaction faction) {
        this.calls.add(new Call("faction-rally", faction, null, null, null));
    }

    @Override
    public void onSpawnSet(Environment environment) {
        this.calls.add(new Call("spawn-set", null, null, environment, null));
    }

    @Override
    public void onExitSet() {
        this.calls.add(new Call("exit-set", null, null, null, null));
    }

    @Override
    public void onKothStart(LunarKoth koth) {
        this.calls.add(new Call("koth-start", null, null, null, koth));
    }

    @Override
    public void onKothStop(LunarKoth koth) {
        this.calls.add(new Call("koth-stop", null, null, null, koth));
    }

    @Override
    public void onConquestStart() {
        this.calls.add(new Call("conquest-start", null, null, null, null));
    }

    @Override
    public void onConquestStop() {
        this.calls.add(new Call("conquest-stop", null, null, null, null));
    }

    @Override
    public void onDtcStart() {
        this.calls.add(new Call("dtc-start", null, null, null, null));
    }

    @Override
    public void onDtcStop() {
        this.calls.add(new Call("dtc-stop", null, null, null, null));
    }

    @Override
    public void onPlayerRegister(Player player) {
        this.calls.add(new Call("player-register", null, player, null, null));
    }

    @Override
    public void onPlayerUnregister(Player player) {
        this.calls.add(new Call("player-unregister", null, player, null, null));
    }

    public static final class Call {

        public final String action;
        public final LunarFaction faction;
        public final Player player;
        public final Environment environment;
        public final LunarKoth koth;

        private Call(String action, LunarFaction faction, Player player, Environment environment, LunarKoth koth) {
            this.action = action;
            this.faction = faction;
            this.player = player;
            this.environment = environment;
            this.koth = koth;
        }
    }
}
