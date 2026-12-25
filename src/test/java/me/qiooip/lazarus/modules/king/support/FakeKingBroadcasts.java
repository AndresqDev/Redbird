package me.qiooip.lazarus.modules.king.support;

import me.qiooip.lazarus.modules.king.api.KingBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeKingBroadcasts implements KingBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
