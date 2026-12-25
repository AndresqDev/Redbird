package me.qiooip.lazarus.modules.settings.support;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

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

public final class TestSettingsPlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<String> chat = new ArrayList<>();
    private final List<Inventory> opened = new ArrayList<>();
    private final Player player;

    public TestSettingsPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("settings-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.chat.add(invocation.getArgument(0));
            return null;
        }).when(this.player).chat(anyString());
        doAnswer(invocation -> {
            this.opened.add(invocation.getArgument(0));
            return null;
        }).when(this.player).openInventory(any(Inventory.class));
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

    public TestSettingsPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<String> chat() {
        return this.chat;
    }

    public List<Inventory> opened() {
        return this.opened;
    }
}
