package me.qiooip.lazarus.modules.border.support;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBorderPlayer {

    private final UUID uuid;
    private final String name;
    private final List<String> messages = new ArrayList<>();
    private final Player player;
    private Entity vehicle;
    private int ejectCalls;

    public TestBorderPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("border-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getVehicle()).thenAnswer(invocation -> this.vehicle);
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.ejectCalls++;
            this.vehicle = null;
            return null;
        }).when(this.player).eject();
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

    public void vehicle(Entity vehicle) {
        this.vehicle = vehicle;
    }

    public int ejectCalls() {
        return this.ejectCalls;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }
}
