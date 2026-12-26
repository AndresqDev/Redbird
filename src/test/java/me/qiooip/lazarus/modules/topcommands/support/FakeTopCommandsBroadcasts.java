package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeTopCommandsBroadcasts implements TopCommandsBroadcasts {

    public final List<Broadcast> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message, String permission) {
        this.messages.add(new Broadcast(message, permission));
    }

    public static final class Broadcast {

        public final String message;
        public final String permission;

        private Broadcast(String message, String permission) {
            this.message = message;
            this.permission = permission;
        }
    }
}
