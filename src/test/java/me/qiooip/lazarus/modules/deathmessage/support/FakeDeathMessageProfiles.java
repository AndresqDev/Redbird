package me.qiooip.lazarus.modules.deathmessage.support;

import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageProfiles;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeDeathMessageProfiles implements DeathMessageProfiles {

    public final Map<String, Integer> playerKills = new HashMap<>();
    public final Map<String, Integer> killerKills = new HashMap<>();
    public final Map<Player, Boolean> deathMessages = new HashMap<>();
    public final List<Player> online = new ArrayList<>();

    @Override
    public int playerKills(OfflinePlayer player) {
        return this.playerKills.getOrDefault(player.getName(), 0);
    }

    @Override
    public Integer killerKills(Player killer) {
        return this.killerKills.get(killer.getName());
    }

    @Override
    public boolean deathMessagesEnabled(Player player) {
        return this.deathMessages.getOrDefault(player, true);
    }

    @Override
    public List<Player> onlinePlayers() {
        return new ArrayList<>(this.online);
    }
}
