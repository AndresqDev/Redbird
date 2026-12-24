package me.qiooip.lazarus.modules.deathban.support;

import org.bukkit.Location;
import org.bukkit.World;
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

public final class TestDeathbanPlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final Player player;
    private boolean online = true;
    private boolean played = true;
    private Location location;

    public TestDeathbanPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("deathban-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        this.location = new Location(world, 1.5D, 64.0D, 2.5D);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.isOnline()).thenAnswer(invocation -> this.online);
        when(this.player.hasPlayedBefore()).thenAnswer(invocation -> this.played);
        when(this.player.getPlayer()).thenAnswer(invocation -> this.online ? this.player : null);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.isPermissionSet(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.toString()).thenReturn("TestDeathbanPlayer:" + name);
        when(this.player.getLocation()).thenAnswer(invocation -> this.location.clone());
        when(this.player.getWorld()).thenReturn(world);
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.messages.addAll(Arrays.asList((String[]) invocation.getArgument(0)));
            return null;
        }).when(this.player).sendMessage(any(String[].class));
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

    public TestDeathbanPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestDeathbanPlayer online(boolean online) {
        this.online = online;
        return this;
    }

    public TestDeathbanPlayer played(boolean played) {
        this.played = played;
        return this;
    }

    public TestDeathbanPlayer location(Location location) {
        this.location = location;
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }
}
