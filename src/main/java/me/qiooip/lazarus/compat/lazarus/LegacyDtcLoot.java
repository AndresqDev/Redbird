package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.dtc.api.DtcLoot;
import org.bukkit.entity.Player;

public final class LegacyDtcLoot implements DtcLoot {

    @Override
    public void openLoot(Player player) {
        player.openInventory(Lazarus.getInstance().getLootManager().getLootByName("DTC").getInventory());
    }
}
