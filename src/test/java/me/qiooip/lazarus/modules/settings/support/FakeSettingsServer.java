package me.qiooip.lazarus.modules.settings.support;

import me.qiooip.lazarus.modules.settings.api.SettingsServer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeSettingsServer implements SettingsServer {

    public final List<Player> onlinePlayers = new ArrayList<>();

    @Override
    public List<Player> getOnlinePlayers() {
        return this.onlinePlayers;
    }
}
