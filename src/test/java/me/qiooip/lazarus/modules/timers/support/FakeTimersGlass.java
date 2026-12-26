package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersGlass;
import me.qiooip.lazarus.modules.timers.api.TimersGlassType;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeTimersGlass implements TimersGlass {

    public final List<GlassCall> calls = new ArrayList<>();

    @Override
    public void clearGlassVisuals(Player player, TimersGlassType type) {
        this.calls.add(new GlassCall(player, type));
    }

    public static final class GlassCall {

        public final Player player;
        public final TimersGlassType type;

        private GlassCall(Player player, TimersGlassType type) {
            this.player = player;
            this.type = type;
        }
    }
}
