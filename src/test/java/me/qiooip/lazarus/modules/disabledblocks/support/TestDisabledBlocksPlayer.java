package me.qiooip.lazarus.modules.disabledblocks.support;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestDisabledBlocksPlayer {

    private final UUID uuid;
    private final String name;
    private final List<String> messages = new ArrayList<>();
    private final Player player;
    private boolean op;

    public TestDisabledBlocksPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("disabled-blocks-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.isOp()).thenAnswer(invocation -> this.op);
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

    public TestDisabledBlocksPlayer op(boolean op) {
        this.op = op;
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }
}
