package me.qiooip.lazarus.modules.economy.support;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class FakePlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final Player player;
    private boolean online = true;
    private boolean playedBefore = true;

    public FakePlayer(String name) {
        this(UUID.randomUUID(), name);
    }

    public FakePlayer(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.isOnline()).thenAnswer(invocation -> this.online);
        when(this.player.hasPlayedBefore()).thenAnswer(invocation -> this.playedBefore);
        when(this.player.getPlayer()).thenAnswer(invocation -> this.online ? this.player : null);
        when(this.player.hasPermission(anyString())).thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.isPermissionSet(anyString())).thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.toString()).thenReturn("FakePlayer:" + name);

        doAnswer(invocation -> {
            this.addMessage(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());

        doAnswer(invocation -> {
            this.addMessage(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(any(String[].class));
    }

    private void addMessage(Object message) {
        if (message instanceof String) {
            this.messages.add((String) message);
        } else if (message instanceof String[]) {
            this.messages.addAll(Arrays.asList((String[]) message));
        }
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

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public FakePlayer online(boolean online) {
        this.online = online;
        return this;
    }

    public FakePlayer playedBefore(boolean playedBefore) {
        this.playedBefore = playedBefore;
        return this;
    }

    public FakePlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }
}
