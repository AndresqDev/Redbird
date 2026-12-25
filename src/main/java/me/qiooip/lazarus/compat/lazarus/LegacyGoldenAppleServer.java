package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LegacyGoldenAppleServer implements GoldenAppleServer {

    @Override
    public List<Player> getOnlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }
}
