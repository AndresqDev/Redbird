package me.qiooip.lazarus.modules.disenchant.support;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestDisenchantPlayer {

    private final UUID uuid;
    private final String name;
    private final List<String> messages = new ArrayList<>();
    private final List<ItemStack> handHistory = new ArrayList<>();
    private final Player player;
    private GameMode gameMode = GameMode.SURVIVAL;
    private ItemStack itemInHand;

    public TestDisenchantPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("disenchant-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getGameMode()).thenAnswer(invocation -> this.gameMode);
        when(this.player.getItemInHand()).thenAnswer(invocation -> this.itemInHand);
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            ItemStack item = invocation.getArgument(0);
            this.itemInHand = item;
            this.handHistory.add(item);
            return null;
        }).when(this.player).setItemInHand(any());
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

    public TestDisenchantPlayer gameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        return this;
    }

    public TestDisenchantPlayer itemInHand(ItemStack item) {
        this.itemInHand = item;
        return this;
    }

    public ItemStack itemInHand() {
        return this.itemInHand;
    }

    public List<ItemStack> handHistory() {
        return this.handHistory;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }
}
