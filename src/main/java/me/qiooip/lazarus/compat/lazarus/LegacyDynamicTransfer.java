package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dynamic.api.DynamicTransfer;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.entity.Player;

public final class LegacyDynamicTransfer implements DynamicTransfer {

    @Override
    public void sendToHub(Player player, String serverName) {
        PlayerUtils.sendToServer(player, serverName);
    }
}
