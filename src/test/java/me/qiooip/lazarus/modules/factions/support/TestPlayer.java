package me.qiooip.lazarus.modules.factions.support;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestPlayer {

    private final UUID uuid;
    private final String name;
    private final List<String> messages;
    private final Player player;
    private final World world;
    private boolean online = true;
    private boolean played = true;
    private Location location;

    public TestPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        this.name = name;
        this.messages = new ArrayList<>();
        this.player = mock(Player.class);
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.location = new Location(this.world, 1.5D, 64.0D, 2.5D);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.isOnline()).thenAnswer(invocation -> this.online);
        when(this.player.hasPlayedBefore()).thenAnswer(invocation -> this.played);
        when(this.player.getPlayer()).thenAnswer(invocation -> this.online ? this.player : null);
        when(this.player.getWorld()).thenReturn(this.world);
        when(this.player.getLocation()).thenAnswer(invocation -> this.location.clone());
        when(this.player.toString()).thenReturn("TestPlayer:" + name);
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

    public TestPlayer online(boolean online) {
        this.online = online;
        return this;
    }

    public TestPlayer played(boolean played) {
        this.played = played;
        return this;
    }

    public TestPlayer location(Location location) {
        this.location = location;
        return this;
    }

    public Location getLocation() {
        return this.location.clone();
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }
}
