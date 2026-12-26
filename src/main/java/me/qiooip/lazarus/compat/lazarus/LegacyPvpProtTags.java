package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtTags;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.entity.Player;

public final class LegacyPvpProtTags implements PvpProtTags {

    @Override
    public void markEnderpearlRefund(Player player) {
        player.setMetadata("enderpearlRefund", PlayerUtils.TRUE_METADATA_VALUE);
    }
}
