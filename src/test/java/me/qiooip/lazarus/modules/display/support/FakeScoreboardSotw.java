package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.ScoreboardSotw;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public final class FakeScoreboardSotw implements ScoreboardSotw {

    public final Set<Player> protectedPlayers = new HashSet<>();

    @Override
    public boolean isUnderSotwProtection(Player player) {
        return this.protectedPlayers.contains(player);
    }
}
