package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicTransfer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeDynamicTransfer implements DynamicTransfer {

    public final List<String> transfers = new ArrayList<>();

    @Override
    public void sendToHub(Player player, String serverName) {
        this.transfers.add(serverName + ":" + player.getName());
    }
}
