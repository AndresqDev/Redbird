package me.qiooip.lazarus.modules.endportal.support;

import me.qiooip.lazarus.modules.endportal.api.EndPortalSelectionCheck;
import me.qiooip.lazarus.modules.endportal.api.EndPortalSelections;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeEndPortalSelections implements EndPortalSelections {

    public final List<Player> toggledPlayers = new ArrayList<>();
    public final List<Player> removedPlayers = new ArrayList<>();
    public EndPortalSelectionCheck lastCheck;
    public int toggleCount;

    @Override
    public void toggleSelection(Player player, EndPortalSelectionCheck check) {
        this.toggledPlayers.add(player);
        this.lastCheck = check;
        this.toggleCount++;
    }

    @Override
    public void removeSelection(Player player) {
        this.removedPlayers.add(player);
    }
}
