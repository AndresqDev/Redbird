package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersScoreboard;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeTimersScoreboard implements TimersScoreboard {

    public final List<PlayerUpdate> playerUpdates = new ArrayList<>();
    public final List<Boolean> onlineUpdates = new ArrayList<>();

    @Override
    public void updateTabRelations(Player player, boolean lunarOnly) {
        this.playerUpdates.add(new PlayerUpdate(player, lunarOnly));
    }

    @Override
    public void updateTabRelationsOnline(boolean lunarOnly) {
        this.onlineUpdates.add(lunarOnly);
    }

    public static final class PlayerUpdate {

        public final Player player;
        public final boolean lunarOnly;

        private PlayerUpdate(Player player, boolean lunarOnly) {
            this.player = player;
            this.lunarOnly = lunarOnly;
        }
    }
}
