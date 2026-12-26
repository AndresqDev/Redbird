package me.qiooip.lazarus.modules.topcommands.support;

import org.bukkit.OfflinePlayer;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestOfflinePlayer {

    private final UUID uuid;
    private final String name;
    private final OfflinePlayer player;
    private boolean online;

    public TestOfflinePlayer(String name, UUID uuid) {
        this.name = name;
        this.uuid = uuid;
        this.player = mock(OfflinePlayer.class);
        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(this.name);
        when(this.player.isOnline()).thenAnswer(invocation -> this.online);
        when(this.player.hasPlayedBefore()).thenReturn(true);
    }

    public TestOfflinePlayer(String name) {
        this(name, UUID.nameUUIDFromBytes(("topcommands-offline:" + name).getBytes()));
    }

    public UUID getUniqueId() {
        return this.uuid;
    }

    public String getName() {
        return this.name;
    }

    public TestOfflinePlayer online(boolean online) {
        this.online = online;
        return this;
    }

    public OfflinePlayer asPlayer() {
        return this.player;
    }
}
