package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtTags;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakePvpProtTags implements PvpProtTags {

    public final List<Player> marked = new ArrayList<>();

    @Override
    public void markEnderpearlRefund(Player player) {
        this.marked.add(player);
    }
}
