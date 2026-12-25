package me.qiooip.lazarus.modules.salvage.support;

import me.qiooip.lazarus.modules.salvage.api.SalvageServer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeSalvageServer implements SalvageServer {

    public final List<Player> onlinePlayers = new ArrayList<>();

    @Override
    public List<Player> getOnlinePlayers() {
        return this.onlinePlayers;
    }
}
