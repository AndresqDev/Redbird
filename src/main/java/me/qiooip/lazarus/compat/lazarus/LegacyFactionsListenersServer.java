package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersServer;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.entity.Player;

public final class LegacyFactionsListenersServer implements FactionsListenersServer {

    @Override
    public boolean purgeActive() {
        return Lazarus.getInstance().getPurgeHandler().isActive();
    }

    @Override
    public void setEnderPearlRefundMetadata(Player player) {
        player.setMetadata("enderpearlRefund", PlayerUtils.TRUE_METADATA_VALUE);
    }
}
