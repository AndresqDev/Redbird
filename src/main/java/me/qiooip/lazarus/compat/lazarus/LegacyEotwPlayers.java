package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.eotw.api.EotwPlayers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LegacyEotwPlayers implements EotwPlayers {

    @Override
    public List<Player> onlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }
}
