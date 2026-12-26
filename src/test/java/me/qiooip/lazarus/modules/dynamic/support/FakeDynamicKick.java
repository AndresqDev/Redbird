package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicKick;
import org.bukkit.entity.Player;

public final class FakeDynamicKick implements DynamicKick {

    public Player player;
    public String kickMessage = "kick";
    public boolean cancelled;
    public int playerCalls;

    @Override
    public Player player() {
        this.playerCalls++;
        return this.player;
    }

    @Override
    public String kickMessage() {
        return this.kickMessage;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
