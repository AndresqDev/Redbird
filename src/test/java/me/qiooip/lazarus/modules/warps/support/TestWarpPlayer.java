package me.qiooip.lazarus.modules.warps.support;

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

public final class TestWarpPlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<Location> teleported = new ArrayList<>();
    private final Player player;
    private final World world;
    private Location location;
    private boolean teleportResult = true;

    public TestWarpPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("warp-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.location = new Location(this.world, 0.5D, 64.0D, 0.5D);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getWorld()).thenReturn(this.world);
        when(this.player.getLocation()).thenAnswer(invocation -> this.location.clone());
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.toString()).thenReturn("TestWarpPlayer:" + name);

        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.messages.addAll(Arrays.asList((String[]) invocation.getArgument(0)));
            return null;
        }).when(this.player).sendMessage(any(String[].class));
        doAnswer(invocation -> {
            this.teleported.add(invocation.getArgument(0));
            return this.teleportResult;
        }).when(this.player).teleport(any(Location.class));
    }

    public Player asPlayer() {
        return this.player;
    }

    public TestWarpPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestWarpPlayer location(Location location) {
        this.location = new Location(this.world, location.getX(), location.getY(), location.getZ(),
            location.getYaw(), location.getPitch());
        return this;
    }

    public TestWarpPlayer teleportResult(boolean teleportResult) {
        this.teleportResult = teleportResult;
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<Location> teleported() {
        return this.teleported;
    }
}
