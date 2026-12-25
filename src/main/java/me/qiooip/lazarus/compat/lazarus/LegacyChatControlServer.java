package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LegacyChatControlServer implements ChatControlServer {

    @Override
    public List<Player> getOnlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }
}
