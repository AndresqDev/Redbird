package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsBroadcasts;
import me.qiooip.lazarus.utils.Messages;

import java.util.function.Consumer;

public final class LegacyBaseCommandsBroadcasts implements BaseCommandsBroadcasts {

    private final Consumer<String> sender;

    public LegacyBaseCommandsBroadcasts() {
        this(Messages::sendMessage);
    }

    public LegacyBaseCommandsBroadcasts(Consumer<String> sender) {
        this.sender = sender;
    }

    @Override
    public void sendMessage(String message) {
        this.sender.accept(message);
    }
}
