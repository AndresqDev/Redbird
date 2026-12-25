package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.foundore.api.FoundOrePlayers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LegacyFoundOrePlayers implements FoundOrePlayers {

    @Override
    public List<Player> getOnlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }
}
