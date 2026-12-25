package me.qiooip.lazarus.modules.restore.support;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestRestorePlayer {

    private final UUID uuid;
    private final String name;
    private final List<String> messages = new ArrayList<>();
    private final List<Inventory> openedInventories = new ArrayList<>();
    private final Player player;
    private final PlayerInventory inventory;
    private final ItemStack[] contents = new ItemStack[36];
    private final ItemStack[] armor = new ItemStack[4];
    private int closeInventoryCalls;

    public TestRestorePlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("restore-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);
        this.inventory = mock(PlayerInventory.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getInventory()).thenReturn(this.inventory);
        when(this.player.toString()).thenReturn("TestRestorePlayer:" + name);

        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.messages.addAll(Arrays.asList((String[]) invocation.getArgument(0)));
            return null;
        }).when(this.player).sendMessage(any(String[].class));
        doAnswer(invocation -> {
            this.openedInventories.add(invocation.getArgument(0));
            return null;
        }).when(this.player).openInventory(any(Inventory.class));
        doAnswer(invocation -> {
            this.closeInventoryCalls++;
            return null;
        }).when(this.player).closeInventory();

        when(this.inventory.getContents()).thenAnswer(invocation -> Arrays.copyOf(this.contents, this.contents.length));
        doAnswer(invocation -> {
            ItemStack[] value = invocation.getArgument(0);
            Arrays.fill(this.contents, null);
            if(value != null) {
                System.arraycopy(value, 0, this.contents, 0, Math.min(value.length, this.contents.length));
            }
            return null;
        }).when(this.inventory).setContents(any());
        when(this.inventory.getArmorContents())
            .thenAnswer(invocation -> Arrays.copyOf(this.armor, this.armor.length));
        doAnswer(invocation -> {
            ItemStack[] value = invocation.getArgument(0);
            Arrays.fill(this.armor, null);
            if(value != null) {
                System.arraycopy(value, 0, this.armor, 0, Math.min(value.length, this.armor.length));
            }
            return null;
        }).when(this.inventory).setArmorContents(any());
        doAnswer(invocation -> {
            int slot = invocation.getArgument(0);
            ItemStack item = invocation.getArgument(1);
            if(slot >= 0 && slot < this.contents.length) {
                this.contents[slot] = item;
            }
            return null;
        }).when(this.inventory).setItem(anyInt(), any());
        when(this.inventory.getItem(anyInt())).thenAnswer(invocation -> {
            int slot = invocation.getArgument(0);
            return slot >= 0 && slot < this.contents.length ? this.contents[slot] : null;
        });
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

    public PlayerInventory inventory() {
        return this.inventory;
    }

    public TestRestorePlayer contents(ItemStack... items) {
        Arrays.fill(this.contents, null);
        System.arraycopy(items, 0, this.contents, 0, items.length);
        return this;
    }

    public TestRestorePlayer armor(ItemStack... items) {
        Arrays.fill(this.armor, null);
        System.arraycopy(items, 0, this.armor, 0, items.length);
        return this;
    }

    public ItemStack[] contents() {
        return Arrays.copyOf(this.contents, this.contents.length);
    }

    public ItemStack[] armor() {
        return Arrays.copyOf(this.armor, this.armor.length);
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<Inventory> openedInventories() {
        return this.openedInventories;
    }

    public int closeInventoryCalls() {
        return this.closeInventoryCalls;
    }
}
