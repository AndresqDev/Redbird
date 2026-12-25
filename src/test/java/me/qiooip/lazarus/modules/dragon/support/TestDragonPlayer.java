package me.qiooip.lazarus.modules.dragon.support;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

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

public final class TestDragonPlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<Inventory> openedInventories = new ArrayList<>();
    private final List<Location> teleported = new ArrayList<>();
    private final List<Entity> teleportedEntities = new ArrayList<>();
    private final Player player;
    private final World world;
    private Location location;

    public TestDragonPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("dragon-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);
        this.world = mock(World.class);
        when(this.world.getEnvironment()).thenReturn(World.Environment.NORMAL);
        this.location = new Location(this.world, 0.5D, 64.0D, 0.5D);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getWorld()).thenReturn(this.world);
        when(this.player.getName()).thenReturn(name);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.getLocation()).thenAnswer(invocation -> this.location.clone());
        when(this.player.toString()).thenReturn("TestDragonPlayer:" + name);

        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.messages.addAll(Arrays.asList((String[]) invocation.getArgument(0)));
            return null;
        }).when(this.player).sendMessage(any(String[].class));
        doAnswer(invocation -> {
            this.openedInventories.add(invocation.getArgument(0));
            return null;
        }).when(this.player).openInventory(any(Inventory.class));
        doAnswer(invocation -> {
            this.teleported.add(invocation.getArgument(0));
            return true;
        }).when(this.player).teleport(any(Location.class));
        doAnswer(invocation -> {
            this.teleportedEntities.add(invocation.getArgument(0));
            return true;
        }).when(this.player).teleport(any(Entity.class));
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

    public TestDragonPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestDragonPlayer location(Location location) {
        this.location = new Location(this.world, location.getX(), location.getY(), location.getZ(),
            location.getYaw(), location.getPitch());
        return this;
    }

    public TestDragonPlayer environment(World.Environment environment) {
        when(this.world.getEnvironment()).thenReturn(environment);
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<Inventory> openedInventories() {
        return this.openedInventories;
    }

    public List<Location> teleported() {
        return this.teleported;
    }

    public List<Entity> teleportedEntities() {
        return this.teleportedEntities;
    }
}
