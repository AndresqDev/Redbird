package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.timers.api.TimersGames;
import org.bukkit.entity.Player;

public final class LegacyTimersGames implements TimersGames {

    @Override
    public boolean eotwActive() {
        return Lazarus.getInstance().getEotwHandler().isActive();
    }

    @Override
    public void startEotw(int delay) {
        Lazarus.getInstance().getEotwHandler().startEotw(delay);
    }

    @Override
    public boolean isPlayerSotwEnabled(Player player) {
        return Lazarus.getInstance().getSotwHandler().isPlayerSotwEnabled(player);
    }

    @Override
    public void showSotwInvisiblePlayers() {
        Lazarus.getInstance().getSotwHandler().showSotwInvisiblePlayers();
    }

    @Override
    public void startPurge(int purgeDuration) {
        Lazarus.getInstance().getPurgeHandler().startPurge(purgeDuration);
    }
}
