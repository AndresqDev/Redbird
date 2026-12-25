package me.qiooip.lazarus.modules.rankrevive.support;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeRankReviveBroadcasts implements RankReviveBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
