package me.qiooip.lazarus.modules.hologram.support;

import me.qiooip.lazarus.modules.hologram.api.HologramPackets;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeHologramPackets implements HologramPackets {

    public final List<Spawn> spawns = new ArrayList<>();
    public final List<Teleport> teleports = new ArrayList<>();
    public final List<Message> messages = new ArrayList<>();
    public final List<Destroy> destroys = new ArrayList<>();

    @Override
    public void spawn(Player player, int entityId, Location location, String message) {
        this.spawns.add(new Spawn(player, entityId, location, message));
    }

    @Override
    public void teleport(Player player, int entityId, Location location) {
        this.teleports.add(new Teleport(player, entityId, location));
    }

    @Override
    public void updateMessage(Player player, int entityId, String message) {
        this.messages.add(new Message(player, entityId, message));
    }

    @Override
    public void destroy(Player player, int entityId) {
        this.destroys.add(new Destroy(player, entityId));
    }

    public void clear() {
        this.spawns.clear();
        this.teleports.clear();
        this.messages.clear();
        this.destroys.clear();
    }

    public static final class Spawn {

        public final Player player;
        public final int entityId;
        public final Location location;
        public final String message;

        private Spawn(Player player, int entityId, Location location, String message) {
            this.player = player;
            this.entityId = entityId;
            this.location = location;
            this.message = message;
        }
    }

    public static final class Teleport {

        public final Player player;
        public final int entityId;
        public final Location location;

        private Teleport(Player player, int entityId, Location location) {
            this.player = player;
            this.entityId = entityId;
            this.location = location;
        }
    }

    public static final class Message {

        public final Player player;
        public final int entityId;
        public final String message;

        private Message(Player player, int entityId, String message) {
            this.player = player;
            this.entityId = entityId;
            this.message = message;
        }
    }

    public static final class Destroy {

        public final Player player;
        public final int entityId;

        private Destroy(Player player, int entityId) {
            this.player = player;
            this.entityId = entityId;
        }
    }
}
