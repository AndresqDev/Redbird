package me.qiooip.lazarus.modules.inventory.support;

import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestInventoryPlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<Inventory> opened = new ArrayList<>();
    private final Player player;
    private final PlayerInventory playerInventory;
    private GameMode gameMode = GameMode.SURVIVAL;
    private ItemStack itemInHand;
    private Block targetBlock;

    public TestInventoryPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("inventory-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);
        this.playerInventory = mock(PlayerInventory.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getInventory()).thenReturn(this.playerInventory);
        when(this.player.getGameMode()).thenAnswer(invocation -> this.gameMode);
        when(this.player.getItemInHand()).thenAnswer(invocation -> this.itemInHand);
        when(this.player.getTargetBlock(org.mockito.ArgumentMatchers.<HashSet<Byte>>isNull(), anyInt()))
            .thenAnswer(invocation -> this.targetBlock);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.itemInHand = invocation.getArgument(0);
            return null;
        }).when(this.player).setItemInHand(any());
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

    public PlayerInventory getPlayerInventory() {
        return this.playerInventory;
    }

    public TestInventoryPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestInventoryPlayer gameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        return this;
    }

    public TestInventoryPlayer itemInHand(ItemStack item) {
        this.itemInHand = item;
        return this;
    }

    public TestInventoryPlayer targetBlock(Block block) {
        this.targetBlock = block;
        return this;
    }

    public ItemStack itemInHand() {
        return this.itemInHand;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<Inventory> opened() {
        return this.opened;
    }
}
