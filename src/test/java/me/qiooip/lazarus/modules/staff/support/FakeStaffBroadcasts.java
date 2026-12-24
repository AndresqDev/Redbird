package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffBroadcasts;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffBroadcasts implements StaffBroadcasts {

    public final List<Broadcast> sent = new ArrayList<>();

    @Override
    public void sendToPermitted(String message, String permission) {
        this.sent.add(new Broadcast(null, message, permission));
    }

    @Override
    public void sendToPermittedWithout(Player excluded, String message, String permission) {
        this.sent.add(new Broadcast(excluded, message, permission));
    }

    public static final class Broadcast {

        public final Player excluded;
        public final String message;
        public final String permission;

        private Broadcast(Player excluded, String message, String permission) {
            this.excluded = excluded;
            this.message = message;
            this.permission = permission;
        }
    }
}
