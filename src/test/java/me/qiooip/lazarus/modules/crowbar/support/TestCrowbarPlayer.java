package me.qiooip.lazarus.modules.crowbar.support;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestCrowbarPlayer {

    private final String name;
    private final Player player;
    private final PlayerInventory inventory;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<ItemStack> handItems = new ArrayList<>();
    private int updateInventoryCalls;

    public TestCrowbarPlayer(String name) {
        this.name = name;
        this.player = mock(Player.class);
        this.inventory = mock(PlayerInventory.class);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getInventory()).thenReturn(this.inventory);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.handItems.add(invocation.getArgument(0));
            return null;
        }).when(this.player).setItemInHand(any(ItemStack.class));
        doAnswer(invocation -> null).when(this.player).updateInventory();
    }

    public String getName() {
        return this.name;
    }

    public Player asPlayer() {
        return this.player;
    }

    public PlayerInventory inventory() {
        return this.inventory;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<ItemStack> handItems() {
        return this.handItems;
    }

    public TestCrowbarPlayer permission(String node) {
        this.permissions.add(node);
        return this;
    }

    public void inventoryUpdateCalled() {
        this.updateInventoryCalls++;
    }

    public int updateInventoryCalls() {
        return this.updateInventoryCalls;
    }
}
