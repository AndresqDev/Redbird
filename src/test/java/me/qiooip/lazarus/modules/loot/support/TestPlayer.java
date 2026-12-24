package me.qiooip.lazarus.modules.loot.support;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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
    private final List<Inventory> openedInventories = new ArrayList<>();
    private final Player player;

    public TestPlayer(String name) {
        this(UUID.randomUUID(), name);
    }

    public TestPlayer(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.hasPermission(anyString())).thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.isPermissionSet(anyString())).thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.toString()).thenReturn("TestPlayer:" + name);

        doAnswer(invocation -> {
            this.addMessage(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());

        doAnswer(invocation -> {
            this.addMessage(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(any(String[].class));

        doAnswer(invocation -> {
            this.openedInventories.add((Inventory) invocation.getArgument(0));
            return null;
        }).when(this.player).openInventory(any(Inventory.class));
    }

    private void addMessage(Object message) {
        if(message instanceof String) {
            this.messages.add((String) message);
        } else if(message instanceof String[]) {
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

    public TestPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<Inventory> openedInventories() {
        return Collections.unmodifiableList(this.openedInventories);
    }
}
