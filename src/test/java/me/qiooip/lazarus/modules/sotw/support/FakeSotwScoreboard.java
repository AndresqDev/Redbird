package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwScoreboard;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeSotwScoreboard implements SotwScoreboard {

    public int updateAllCalls;
    public final List<Player> updated = new ArrayList<>();

    @Override
    public void updateAll() {
        this.updateAllCalls++;
    }

    @Override
    public void update(Player player) {
        this.updated.add(player);
    }
}
