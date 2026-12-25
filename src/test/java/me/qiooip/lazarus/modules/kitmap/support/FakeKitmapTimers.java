package me.qiooip.lazarus.modules.kitmap.support;

import me.qiooip.lazarus.modules.kitmap.api.KitmapTimers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeKitmapTimers implements KitmapTimers {

    public int clearPvpProtectionsCalls;
    public final List<Player> cancelledTeleports = new ArrayList<>();

    @Override
    public void clearPvpProtections() {
        this.clearPvpProtectionsCalls++;
    }

    @Override
    public void cancelTeleport(Player player) {
        this.cancelledTeleports.add(player);
    }
}
