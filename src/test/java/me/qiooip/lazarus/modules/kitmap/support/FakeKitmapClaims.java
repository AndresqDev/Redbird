package me.qiooip.lazarus.modules.kitmap.support;

import me.qiooip.lazarus.modules.kitmap.api.KitmapClaims;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public final class FakeKitmapClaims implements KitmapClaims {

    public final Set<Player> safezones = new HashSet<>();

    @Override
    public boolean isSafezone(Player player) {
        return this.safezones.contains(player);
    }
}
