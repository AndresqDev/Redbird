package me.qiooip.lazarus.modules.headdrop.support;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestHeadDropPlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final Player player;
    private Location location;

    public TestHeadDropPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("headdrop-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);
        this.location = mock(Location.class);
        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getLocation()).thenAnswer(invocation -> this.location);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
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

    public TestHeadDropPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestHeadDropPlayer location(Location location) {
        this.location = location;
        return this;
    }

    public TestHeadDropPlayer killer(Player killer) {
        when(this.player.getKiller()).thenReturn(killer);
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }
}
