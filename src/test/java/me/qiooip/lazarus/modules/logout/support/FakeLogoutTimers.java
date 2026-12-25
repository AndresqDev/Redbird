package me.qiooip.lazarus.modules.logout.support;

import me.qiooip.lazarus.modules.logout.api.LogoutTimers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FakeLogoutTimers implements LogoutTimers {

    public final Set<Player> active = new HashSet<>();
    public final List<Player> checked = new ArrayList<>();
    public final List<Player> activated = new ArrayList<>();
    public final List<Player> cancelled = new ArrayList<>();

    @Override
    public boolean isActive(Player player) {
        this.checked.add(player);
        return this.active.contains(player);
    }

    @Override
    public void cancel(Player player) {
        this.cancelled.add(player);
        this.active.remove(player);
    }

    @Override
    public void activate(Player player) {
        this.activated.add(player);
        this.active.add(player);
    }
}
