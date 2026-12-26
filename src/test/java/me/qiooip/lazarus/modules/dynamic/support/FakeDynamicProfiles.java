package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicProfiles;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeDynamicProfiles implements DynamicProfiles {

    public final List<String> calls = new ArrayList<>();

    @Override
    public void updateLastLocation(Player player) {
        this.calls.add("last:" + player.getName());
    }

    @Override
    public void updateDeathStats(Player player, String deathMessage) {
        this.calls.add("death:" + player.getName() + ":" + deathMessage);
    }

    @Override
    public void updateKillStats(Player killer, String deathMessage) {
        this.calls.add("kill:" + killer.getName() + ":" + deathMessage);
    }
}
