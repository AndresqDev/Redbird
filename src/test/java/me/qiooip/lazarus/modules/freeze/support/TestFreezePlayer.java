package me.qiooip.lazarus.modules.freeze.support;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestFreezePlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<PotionEffect> addedEffects = new ArrayList<>();
    private final List<PotionEffectType> removedEffects = new ArrayList<>();
    private final Player player;
    private float walkSpeed = 0.2F;
    private int foodLevel = 20;
    private boolean sprinting;
    private boolean allowFlight;
    private boolean flying;
    private boolean dead;

    public TestFreezePlayer(String name) {
        this.uuid = UUID.nameUUIDFromBytes(("freeze-player:" + name).getBytes());
        this.name = name;
        this.player = mock(Player.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.isDead()).thenAnswer(invocation -> this.dead);
        when(this.player.toString()).thenReturn("TestFreezePlayer:" + name);

        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.messages.addAll(Arrays.asList((String[]) invocation.getArgument(0)));
            return null;
        }).when(this.player).sendMessage(any(String[].class));
        doAnswer(invocation -> {
            this.walkSpeed = invocation.getArgument(0);
            return null;
        }).when(this.player).setWalkSpeed(anyFloat());
        doAnswer(invocation -> {
            this.foodLevel = invocation.getArgument(0);
            return null;
        }).when(this.player).setFoodLevel(anyInt());
        doAnswer(invocation -> {
            this.sprinting = invocation.getArgument(0);
            return null;
        }).when(this.player).setSprinting(anyBoolean());
        doAnswer(invocation -> {
            this.allowFlight = invocation.getArgument(0);
            return null;
        }).when(this.player).setAllowFlight(anyBoolean());
        doAnswer(invocation -> {
            this.flying = invocation.getArgument(0);
            return null;
        }).when(this.player).setFlying(anyBoolean());
        doAnswer(invocation -> {
            this.addedEffects.add(invocation.getArgument(0));
            return null;
        }).when(this.player).addPotionEffect(any(PotionEffect.class));
        doAnswer(invocation -> {
            this.removedEffects.add(invocation.getArgument(0));
            return null;
        }).when(this.player).removePotionEffect(any(PotionEffectType.class));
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

    public TestFreezePlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestFreezePlayer walkSpeed(float walkSpeed) {
        this.walkSpeed = walkSpeed;
        return this;
    }

    public TestFreezePlayer foodLevel(int foodLevel) {
        this.foodLevel = foodLevel;
        return this;
    }

    public TestFreezePlayer dead(boolean dead) {
        this.dead = dead;
        return this;
    }

    public float walkSpeed() {
        return this.walkSpeed;
    }

    public int foodLevel() {
        return this.foodLevel;
    }

    public boolean sprinting() {
        return this.sprinting;
    }

    public boolean allowFlight() {
        return this.allowFlight;
    }

    public boolean flying() {
        return this.flying;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<PotionEffect> addedEffects() {
        return this.addedEffects;
    }

    public List<PotionEffectType> removedEffects() {
        return this.removedEffects;
    }
}
