package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.killstreak.api.KillstreakBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyKillstreakBroadcasts implements KillstreakBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }
}
