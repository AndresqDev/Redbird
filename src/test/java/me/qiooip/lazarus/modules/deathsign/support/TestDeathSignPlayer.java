package me.qiooip.lazarus.modules.deathsign.support;

import org.bukkit.entity.Player;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestDeathSignPlayer {

    private final UUID uuid;
    private final String name;
    private final Player player;

    public TestDeathSignPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("deathsign-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);
        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
    }

    public Player asPlayer() {
        return this.player;
    }

    public String getName() {
        return this.name;
    }

    public Player killer(Player killer) {
        when(this.player.getKiller()).thenReturn(killer);
        return this.player;
    }
}
