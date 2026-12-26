package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtOwner;
import org.bukkit.entity.Player;

public final class FakePvpProtOwner implements PvpProtOwner {

    public boolean safezone;
    public boolean cancelsEntrance;
    public int safezoneCalls;
    public int cancelsCalls;
    public Player lastCancelsPlayer;

    @Override
    public boolean isSafezone() {
        this.safezoneCalls++;
        return this.safezone;
    }

    @Override
    public boolean cancelsEntrance(Player player) {
        this.cancelsCalls++;
        this.lastCancelsPlayer = player;
        return this.cancelsEntrance;
    }
}
