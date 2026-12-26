package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.display.api.DisplayNms;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.entity.Player;

public final class LegacyDisplayNms implements DisplayNms {

    @Override
    public PlayerScoreboard newPlayerScoreboard(Player player) {
        return NmsUtils.getInstance().getNewPlayerScoreboard(player);
    }

    @Override
    public PlayerTab newPlayerTab(Player player) {
        return NmsUtils.getInstance().getNewPlayerTab(player);
    }

    @Override
    public int clientVersion(Player player) {
        return NmsUtils.getInstance().getClientVersion(player);
    }

    @Override
    public void sendHeaderAndFooter(Player player) {
        NmsUtils.getInstance().sendHeaderAndFooter(player);
    }
}
