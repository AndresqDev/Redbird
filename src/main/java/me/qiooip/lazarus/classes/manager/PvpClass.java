package me.qiooip.lazarus.classes.manager;

import me.qiooip.lazarus.compat.lazarus.LegacyPvpScoreboard;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PvpClass {

    private final me.qiooip.lazarus.modules.pvp.classes.PvpClass delegate;

    public PvpClass(me.qiooip.lazarus.modules.pvp.classes.PvpClass delegate) {
        this.delegate = delegate;
    }

    public String getName() { return this.delegate.getName(); }
    public String getDisplayName() { return this.delegate.getDisplayName(); }
    public boolean isActive(Player player) { return this.delegate.isActive(player); }
    public void activateClass(UUID uuid) { this.delegate.activateClass(uuid); }
    public void checkEquipmentChange(Player player) { this.delegate.checkEquipmentChange(player); }
    public void applyScoreboardLines(Player player, PlayerScoreboard scoreboard) {
        this.delegate.applyScoreboardLines(player, new LegacyPvpScoreboard(scoreboard));
    }
    public void applyActiveScoreboardLines(Player player, PlayerScoreboard scoreboard) {
        this.delegate.applyActiveScoreboardLines(player, new LegacyPvpScoreboard(scoreboard));
    }
    public me.qiooip.lazarus.modules.pvp.classes.PvpClass delegate() { return this.delegate; }
}
