package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwPlayers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class FakeSotwPlayers implements SotwPlayers {

    public final List<Player> online = new ArrayList<>();
    public final Set<Player> vanished = Collections.newSetFromMap(new IdentityHashMap<>());
    public final List<VisibilityAction> actions = new ArrayList<>();
    public int onlineCalls;
    public int vanishCalls;

    @Override
    public java.util.Collection<? extends Player> onlinePlayers() {
        this.onlineCalls++;
        return new ArrayList<>(this.online);
    }

    @Override
    public boolean isVanished(Player player) {
        this.vanishCalls++;
        return this.vanished.contains(player);
    }

    @Override
    public void hide(Player viewer, Player target) {
        this.actions.add(new VisibilityAction("hide", viewer, target));
    }

    @Override
    public void show(Player viewer, Player target) {
        this.actions.add(new VisibilityAction("show", viewer, target));
    }

    public static final class VisibilityAction {

        public final String type;
        public final Player viewer;
        public final Player target;

        private VisibilityAction(String type, Player viewer, Player target) {
            this.type = type;
            this.viewer = viewer;
            this.target = target;
        }
    }
}
