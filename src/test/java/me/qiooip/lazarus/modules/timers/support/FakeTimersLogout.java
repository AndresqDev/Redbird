package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersLogout;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeTimersLogout implements TimersLogout {

    public final List<Player> logouts = new ArrayList<>();

    @Override
    public void logout(Player player) {
        this.logouts.add(player);
    }
}
