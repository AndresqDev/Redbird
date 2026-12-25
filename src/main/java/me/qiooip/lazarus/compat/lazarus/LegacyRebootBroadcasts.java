package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.reboot.api.RebootBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyRebootBroadcasts implements RebootBroadcasts {

    @Override
    public void send(String message) {
        Messages.sendMessage(message);
    }
}
