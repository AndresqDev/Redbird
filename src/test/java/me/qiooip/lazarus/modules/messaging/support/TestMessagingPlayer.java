package me.qiooip.lazarus.modules.messaging.support;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestMessagingPlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<SoundCall> sounds = new ArrayList<>();
    private final Player player;

    public TestMessagingPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("messaging-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.sounds.add(new SoundCall(invocation.getArgument(1), invocation.getArgument(2),
                invocation.getArgument(3)));
            return null;
        }).when(this.player).playSound(any(), any(Sound.class), anyFloat(), anyFloat());
    }

    public UUID getUniqueId() {
        return this.uuid;
    }

    public String getName() {
        return this.name;
    }

    public Player asPlayer() {
        return this.player;
    }

    public TestMessagingPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<SoundCall> sounds() {
        return this.sounds;
    }

    public static final class SoundCall {

        public final Sound sound;
        public final float volume;
        public final float pitch;

        private SoundCall(Sound sound, float volume, float pitch) {
            this.sound = sound;
            this.volume = volume;
            this.pitch = pitch;
        }
    }
}
