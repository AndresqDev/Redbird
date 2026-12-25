package me.qiooip.lazarus.modules.autosmelt.support;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestAutoSmeltPlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final Player player;
    private GameMode gameMode = GameMode.SURVIVAL;
    private ItemStack itemInHand;

    public TestAutoSmeltPlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("autosmelt-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);
        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getGameMode()).thenAnswer(invocation -> this.gameMode);
        when(this.player.getItemInHand()).thenAnswer(invocation -> this.itemInHand);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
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

    public TestAutoSmeltPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestAutoSmeltPlayer gameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        return this;
    }

    public TestAutoSmeltPlayer itemInHand(ItemStack item) {
        this.itemInHand = item;
        return this;
    }
}
