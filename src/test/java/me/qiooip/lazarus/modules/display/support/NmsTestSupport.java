package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.nms.PacketSink;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class NmsTestSupport {

    private NmsTestSupport() {
    }

    public static Scoreboard craftScoreboard_1_7() {
        try {
            Constructor<?> constructor = org.bukkit.craftbukkit.v1_7_R4.scoreboard.CraftScoreboard.class
                .getDeclaredConstructor(net.minecraft.server.v1_7_R4.Scoreboard.class);
            constructor.setAccessible(true);
            return (Scoreboard) constructor.newInstance(new net.minecraft.server.v1_7_R4.Scoreboard());
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public static Scoreboard craftScoreboard_1_8() {
        try {
            Constructor<?> constructor = org.bukkit.craftbukkit.v1_8_R3.scoreboard.CraftScoreboard.class
                .getDeclaredConstructor(net.minecraft.server.v1_8_R3.Scoreboard.class);
            constructor.setAccessible(true);
            return (Scoreboard) constructor.newInstance(new net.minecraft.server.v1_8_R3.Scoreboard());
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public static Fixture fixture(String name) {
        Player player = mock(Player.class);
        when(player.getName()).thenReturn(name);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        List<Object> packets = new ArrayList<>();
        PacketSink sink = packets::add;
        return new Fixture(player, sink, packets);
    }

    public static Object field(Object target, String name) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public static final class Fixture {

        public final Player player;
        public final PacketSink sink;
        public final List<Object> packets;

        private Fixture(Player player, PacketSink sink, List<Object> packets) {
            this.player = player;
            this.sink = sink;
            this.packets = packets;
        }
    }
}
