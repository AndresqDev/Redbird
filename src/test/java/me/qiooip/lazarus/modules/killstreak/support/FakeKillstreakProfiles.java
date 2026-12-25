package me.qiooip.lazarus.modules.killstreak.support;

import me.qiooip.lazarus.modules.killstreak.api.KillstreakProfiles;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeKillstreakProfiles implements KillstreakProfiles {

    public final Map<Player, Integer> streaks = new HashMap<>();
    public final List<Player> added = new ArrayList<>();
    public final List<Player> reset = new ArrayList<>();

    @Override
    public int addKillstreak(Player player) {
        this.added.add(player);
        int value = this.streaks.getOrDefault(player, 0) + 1;
        this.streaks.put(player, value);
        return value;
    }

    @Override
    public int resetKillstreak(Player player) {
        this.reset.add(player);
        int value = this.streaks.getOrDefault(player, 0);
        this.streaks.put(player, 0);
        return value;
    }
}
