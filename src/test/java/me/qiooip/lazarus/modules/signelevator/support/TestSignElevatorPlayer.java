package me.qiooip.lazarus.modules.signelevator.support;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestSignElevatorPlayer {

    private final String name;
    private final Player player;
    private final Location location;
    private final List<String> messages = new ArrayList<>();
    private final List<Location> teleports = new ArrayList<>();

    public TestSignElevatorPlayer(String name, World world, double x, double y, double z) {
        this.name = name;
        this.player = mock(Player.class);
        this.location = new Location(world, x, y, z, 15.0F, 30.0F);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getLocation()).thenReturn(this.location);
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            Location target = invocation.getArgument(0);
            this.teleports.add(target.clone());
            return true;
        }).when(this.player).teleport(any(Location.class));
    }

    public String getName() {
        return this.name;
    }

    public Player asPlayer() {
        return this.player;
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
