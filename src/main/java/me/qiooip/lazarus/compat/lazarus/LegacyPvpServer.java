package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvp.api.PvpServer;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyPvpServer implements PvpServer {

    @Override
    public void log(String message) {
        Lazarus.getInstance().log(message);
    }

    @Override
    public void broadcast(String message) {
        Messages.sendMessage(message);
    }
}
