package me.qiooip.lazarus.modules.reboot.support;

import me.qiooip.lazarus.modules.reboot.api.RebootServer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeRebootServer implements RebootServer {

    public final List<Player> players = new ArrayList<>();
    public final List<String> events = new ArrayList<>();

    @Override
    public List<Player> onlinePlayers() {
        return this.players;
    }

    @Override
    public void kick(Player player, String reason) {
        this.events.add("kick:" + player.getName() + ":" + reason);
    }

    @Override
    public void setupRestartScript() {
        this.events.add("script");
    }

    @Override
    public void shutdown() {
        this.events.add("shutdown");
    }

    public void addPlayers(Player... players) {
        this.players.addAll(Arrays.asList(players));
    }
}
