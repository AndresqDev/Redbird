package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyRankReviveBroadcasts implements RankReviveBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }
}
