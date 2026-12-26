package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.DisplayLunar;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeDisplayLunar implements DisplayLunar {

    public final List<NametagOverride> overrides = new ArrayList<>();

    @Override
    public void overrideNametag(Player target, List<String> nametag, Player viewer) {
        this.overrides.add(new NametagOverride(target, new ArrayList<>(nametag), viewer));
    }

    public static final class NametagOverride {

        public final Player target;
        public final List<String> nametag;
        public final Player viewer;

        private NametagOverride(Player target, List<String> nametag, Player viewer) {
            this.target = target;
            this.nametag = nametag;
            this.viewer = viewer;
        }
    }
}
