package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsNms;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeBaseCommandsNms implements BaseCommandsNms {

    public boolean spigot18;
    public int spigot18Calls;
    public int toggleCalls;
    public int invulnerableCalls;
    public int pingCalls;
    public int ping;
    public final Map<Player, Boolean> invulnerable = new HashMap<>();
    public final List<Player> toggled = new ArrayList<>();

    @Override
    public boolean isSpigot18() {
        this.spigot18Calls++;
        return this.spigot18;
    }

    @Override
    public void toggleInvulnerable(Player player) {
        this.toggleCalls++;
        this.toggled.add(player);
        this.invulnerable.put(player, !this.invulnerable.getOrDefault(player, false));
    }

    @Override
    public boolean isInvulnerable(Player player) {
        this.invulnerableCalls++;
        return this.invulnerable.getOrDefault(player, false);
    }

    @Override
    public int getPing(Player player) {
        this.pingCalls++;
        return this.ping;
    }
}
