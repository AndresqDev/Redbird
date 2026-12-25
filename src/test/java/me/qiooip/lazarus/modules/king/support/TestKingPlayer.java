package me.qiooip.lazarus.modules.king.support;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestKingPlayer {

    private final UUID uuid;
    private final String name;
    private final Player player;
    private final PlayerInventory inventory;
    private final List<String> messages = new ArrayList<>();
    private final List<String> inventoryEvents = new ArrayList<>();
    private World world;

    public TestKingPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("king-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);
        this.inventory = mock(PlayerInventory.class);
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(this.name);
        when(this.player.getWorld()).thenReturn(this.world);
        when(this.player.getInventory()).thenReturn(this.inventory);
        doAnswer(invocation -> {
            this.inventoryEvents.add("clear");
            return null;
        }).when(this.inventory).clear();
        doAnswer(invocation -> {
            this.inventoryEvents.add("armor:" + invocation.getArgument(0));
            return null;
        }).when(this.inventory).setArmorContents(null);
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

    public PlayerInventory getInventory() {
        return this.inventory;
    }

    public List<String> messages() {
        return this.messages;
    }

    public List<String> inventoryEvents() {
        return this.inventoryEvents;
    }

    public void setLocation(Location location) {
        when(this.player.getLocation()).thenReturn(location);
    }

    public void setWorld(World world) {
        this.world = world;
        when(this.player.getWorld()).thenReturn(world);
    }

    public void setKiller(Player killer) {
        when(this.player.getKiller()).thenReturn(killer);
    }
}
