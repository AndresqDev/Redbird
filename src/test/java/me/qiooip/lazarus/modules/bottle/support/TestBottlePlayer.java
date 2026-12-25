package me.qiooip.lazarus.modules.bottle.support;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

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

public final class TestBottlePlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<Item> droppedItems = new ArrayList<>();
    private final Player player;
    private final World world;
    private final Location location;
    private int level;
    private int givenLevels;
    private ItemStack itemInHand;

    public TestBottlePlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("bottle-player:" + name).getBytes());
        this.name = name;
        this.world = mock(World.class);
        this.location = mock(Location.class);
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getWorld()).thenReturn(this.world);
        when(this.player.getLocation()).thenReturn(this.location);
        when(this.player.getLevel()).thenAnswer(invocation -> this.level);
        when(this.player.getItemInHand()).thenAnswer(invocation -> this.itemInHand);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.level = (Integer) invocation.getArgument(0);
            return null;
        }).when(this.player).setLevel(org.mockito.ArgumentMatchers.anyInt());
        doAnswer(invocation -> {
            this.givenLevels += (Integer) invocation.getArgument(0);
            return null;
        }).when(this.player).giveExpLevels(org.mockito.ArgumentMatchers.anyInt());
        doAnswer(invocation -> {
            this.itemInHand = invocation.getArgument(0);
            return null;
        }).when(this.player).setItemInHand(any());
        doAnswer(invocation -> {
            Item item = mock(Item.class);
            this.droppedItems.add(item);
            return item;
        }).when(this.world).dropItemNaturally(any(), any());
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

    public World getWorld() {
        return this.world;
    }

    public Location getLocation() {
        return this.location;
    }

    public TestBottlePlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestBottlePlayer level(int level) {
        this.level = level;
        return this;
    }

    public TestBottlePlayer itemInHand(ItemStack item) {
        this.itemInHand = item;
        return this;
    }

    public int level() {
        return this.level;
    }

    public int givenLevels() {
        return this.givenLevels;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<Item> droppedItems() {
        return this.droppedItems;
    }
}
