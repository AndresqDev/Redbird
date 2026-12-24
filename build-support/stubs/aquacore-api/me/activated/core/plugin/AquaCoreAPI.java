package me.activated.core.plugin;

import java.util.UUID;
import me.activated.core.api.player.PlayerData;
import me.activated.core.api.rank.RankData;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class AquaCoreAPI {
    public static AquaCoreAPI INSTANCE;

    public PlayerData getPlayerData(UUID uuid) {
        throw new UnsupportedOperationException();
    }

    public ChatColor getPlayerNameColor(UUID uuid) {
        throw new UnsupportedOperationException();
    }

    public RankData getPlayerRank(UUID uuid) {
        throw new UnsupportedOperationException();
    }

    public String getTagFormat(Player player) {
        throw new UnsupportedOperationException();
    }
}
