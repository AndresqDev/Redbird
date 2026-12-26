package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.modules.factions.api.FactionsScoreboards;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeFactionsScoreboards implements FactionsScoreboards {

    public final List<TabCall> calls = new ArrayList<>();

    @Override
    public void updateTabRelations(List<Player> updateFor, List<Player> toUpdate, boolean lunarOnly) {
        this.calls.add(new TabCall(new ArrayList<>(updateFor), new ArrayList<>(toUpdate), lunarOnly));
    }

    public static final class TabCall {

        public final List<Player> updateFor;
        public final List<Player> toUpdate;
        public final boolean lunarOnly;

        private TabCall(List<Player> updateFor, List<Player> toUpdate, boolean lunarOnly) {
            this.updateFor = updateFor;
            this.toUpdate = toUpdate;
            this.lunarOnly = lunarOnly;
        }
    }
}
