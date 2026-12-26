package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsNms;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.entity.Player;

public final class LegacyBaseCommandsNms implements BaseCommandsNms {

    @Override
    public boolean isSpigot18() {
        return NmsUtils.getInstance().isSpigot18();
    }

    @Override
    public void toggleInvulnerable(Player player) {
        NmsUtils.getInstance().toggleInvulnerable(player);
    }

    @Override
    public boolean isInvulnerable(Player player) {
        return NmsUtils.getInstance().isInvulnerable(player);
    }

    @Override
    public int getPing(Player player) {
        return NmsUtils.getInstance().getPing(player);
    }
}
