package me.qiooip.lazarus.modules.factions.listeners.api;

import org.bukkit.entity.Player;

public interface FactionsListenersServer {

    boolean purgeActive();

    void setEnderPearlRefundMetadata(Player player);
}
