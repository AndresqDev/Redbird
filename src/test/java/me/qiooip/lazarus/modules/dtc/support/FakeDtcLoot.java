package me.qiooip.lazarus.modules.dtc.support;

import me.qiooip.lazarus.modules.dtc.api.DtcLoot;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeDtcLoot implements DtcLoot {

    public final List<Player> players = new ArrayList<>();

    @Override
    public void openLoot(Player player) {
        this.players.add(player);
    }
}
