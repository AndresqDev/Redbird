package me.qiooip.lazarus.modules.topcommands.support;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestPlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final Player player;
    private boolean op;
    private boolean online = true;
    private boolean playedBefore = true;
    private Location location;
    private int locationCalls;

    public TestPlayer(String name) {
        this(name, UUID.nameUUIDFromBytes(("topcommands-player:" + name).getBytes()));
    }

    public TestPlayer(String name, UUID uuid) {
        this.name = name;
        this.uuid = uuid;
        this.player = mock(Player.class);
        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(this.name);
        when(this.player.hasPermission(anyString())).thenAnswer(invocation ->
            this.op || this.permissions.contains(invocation.getArgument(0)));
        when(this.player.isOp()).thenAnswer(invocation -> this.op);
        when(this.player.getLocation()).thenAnswer(invocation -> {
            this.locationCalls++;
            return this.location;
        });
        when(this.player.isOnline()).thenAnswer(invocation -> this.online);
        when(this.player.hasPlayedBefore()).thenAnswer(invocation -> this.playedBefore);
        doAnswer(invocation -> {
            String line = invocation.getArgument(0);
            if(line != null) {
                this.messages.add(line);
            }
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            String[] lines = invocation.getArgument(0);
            if(lines != null) {
                for(String line : lines) {
                    this.messages.add(line);
                }
            }
            return null;
        }).when(this.player).sendMessage(any(String[].class));
    }

    public TestPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestPlayer op() {
        this.op = true;
        return this;
    }

    public TestPlayer online(boolean online) {
        this.online = online;
        return this;
    }

    public TestPlayer playedBefore(boolean playedBefore) {
        this.playedBefore = playedBefore;
        return this;
    }

    public TestPlayer location(Location location) {
        this.location = location;
        return this;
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

    public int locationCalls() {
        return this.locationCalls;
    }
}
