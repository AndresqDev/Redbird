package me.qiooip.lazarus.modules.stats.support;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestStatsPlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<Inventory> openedInventories = new ArrayList<>();
    private final Map<Material, Integer> mined = new EnumMap<>(Material.class);
    private final Player player;
    private GameMode gameMode = GameMode.SURVIVAL;
    private ItemStack itemInHand;

    public TestStatsPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("stats-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.getGameMode()).thenAnswer(invocation -> this.gameMode);
        when(this.player.getItemInHand()).thenAnswer(invocation -> this.itemInHand);
        when(this.player.getStatistic(any(Statistic.class), any(Material.class)))
            .thenAnswer(invocation -> this.mined.getOrDefault(invocation.getArgument(1), 0));
        when(this.player.toString()).thenReturn("TestStatsPlayer:" + name);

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

    public TestStatsPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestStatsPlayer gameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        return this;
    }

    public TestStatsPlayer itemInHand(ItemStack itemInHand) {
        this.itemInHand = itemInHand;
        return this;
    }

    public TestStatsPlayer mined(Material material, int amount) {
        this.mined.put(material, amount);
        return this;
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
}
