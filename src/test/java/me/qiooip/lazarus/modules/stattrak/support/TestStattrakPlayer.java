package me.qiooip.lazarus.modules.stattrak.support;

import org.bukkit.entity.Player;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestStattrakPlayer {

    private final String name;
    private final Player player;

    public TestStattrakPlayer(String name) {
        this.name = name;
        this.player = mock(Player.class);
        when(this.player.getName()).thenReturn(name);
    }

    public String getName() {
        return this.name;
    }

    public Player asPlayer() {
        return this.player;
    }
}
