package me.qiooip.lazarus.modules.hologram.support;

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

public final class TestPlayer {

    private final UUID uuid;
    private final String name;
    private final World world;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<Location> teleports = new ArrayList<>();
    private final Player player;
    private Location location;
    private Location eyeLocation;
    private boolean teleportResult = true;

    public TestPlayer(String name, World world) {
        this.uuid = UUID.nameUUIDFromBytes(("player:" + name).getBytes());
        this.name = name;
        this.world = world;
        this.location = new Location(world, 0.5D, 64D, 0.5D);
        this.eyeLocation = new Location(world, 0.5D, 65.62D, 0.5D);
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getWorld()).thenReturn(world);
        when(this.player.getLocation()).thenAnswer(invocation -> this.location.clone());
        when(this.player.getEyeLocation()).thenAnswer(invocation -> this.eyeLocation.clone());
        when(this.player.hasPermission(anyString())).thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.isPermissionSet(anyString())).thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.toString()).thenReturn("TestPlayer:" + name);

        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());

        doAnswer(invocation -> {
            this.messages.addAll(Arrays.asList((String[]) invocation.getArgument(0)));
            return null;
        }).when(this.player).sendMessage(any(String[].class));

        doAnswer(invocation -> {
            if(!this.teleportResult) return false;
            Location target = invocation.getArgument(0);
            this.teleports.add(target.clone());
            this.location = target.clone();
            this.eyeLocation = target.clone();
            return true;
        }).when(this.player).teleport(any(Location.class));
    }

    public UUID getUniqueId() {
        return this.uuid;
    }

    public String getName() {
        return this.name;
    }

    public World getWorld() {
        return this.world;
    }

    public Player asPlayer() {
        return this.player;
    }

    public TestPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestPlayer location(double x, double y, double z) {
        this.location = new Location(this.world, x, y, z);
        this.eyeLocation = new Location(this.world, x, y + 1.62D, z);
        return this;
    }

    public TestPlayer eyeLocation(double x, double y, double z) {
        this.eyeLocation = new Location(this.world, x, y, z);
        return this;
    }

    public TestPlayer teleportResult(boolean result) {
        this.teleportResult = result;
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<Location> teleports() {
        return this.teleports;
    }
}
