package me.qiooip.lazarus.modules.killstreak.support;

import me.qiooip.lazarus.modules.killstreak.api.KillstreakBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeKillstreakBroadcasts implements KillstreakBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
