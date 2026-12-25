package me.qiooip.lazarus.modules.killstreak.support;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestKillstreakPlayer {

    private final String name;
    private final Player player;
    private final List<String> messages = new ArrayList<>();

    public TestKillstreakPlayer(String name) {
        this.name = name;
        this.player = mock(Player.class);
        when(this.player.getName()).thenReturn(name);
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
    }

    public String getName() {
        return this.name;
    }

    public Player asPlayer() {
        return this.player;
    }

    public TestKillstreakPlayer killer(Player killer) {
        when(this.player.getKiller()).thenReturn(killer);
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }
}
