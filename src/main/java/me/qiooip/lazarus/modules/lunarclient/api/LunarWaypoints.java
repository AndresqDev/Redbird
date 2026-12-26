package me.qiooip.lazarus.modules.lunarclient.api;

import org.bukkit.World.Environment;
import org.bukkit.entity.Player;

public interface LunarWaypoints {

    void onFactionDisband(LunarFaction faction);

    void onPlayerJoinFaction(Player player);

    void onPlayerLeaveFaction(Player player);

    void onFactionFocused(LunarFaction faction);

    void onFactionUnfocused(LunarFaction faction);

    void onFactionSetHome(LunarFaction faction);

    void onFactionRally(LunarFaction faction);

    void onSpawnSet(Environment environment);

    void onExitSet();

    void onKothStart(LunarKoth koth);

    void onKothStop(LunarKoth koth);

    void onConquestStart();

    void onConquestStop();

    void onDtcStart();

    void onDtcStop();

    void onPlayerRegister(Player player);

    void onPlayerUnregister(Player player);
}
