package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent.KickType;
import me.qiooip.lazarus.modules.timers.api.TimersLogout;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.entity.Player;

public final class LegacyTimersLogout implements TimersLogout {

    @Override
    public void logout(Player player) {
        player.setMetadata("logout", PlayerUtils.TRUE_METADATA_VALUE);

        LazarusKickEvent event = new LazarusKickEvent(player, KickType.LOGOUT, Language.LOGOUT_KICK_MESSAGE);

        if(!event.isCancelled()) {
            player.kickPlayer(Language.LOGOUT_KICK_MESSAGE);
        }
    }
}
