package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.sotw.api.SotwPlayers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collection;

public final class LegacySotwPlayers implements SotwPlayers {

    @Override
    public Collection<? extends Player> onlinePlayers() {
        return Bukkit.getOnlinePlayers();
    }

    @Override
    public boolean isVanished(Player player) {
        return Lazarus.getInstance().getVanishManager().isVanished(player);
    }

    @Override
    public void hide(Player viewer, Player target) {
        viewer.hidePlayer(target);
    }

    @Override
    public void show(Player viewer, Player target) {
        viewer.showPlayer(target);
    }
}
