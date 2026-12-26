package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.function.Consumer;

public interface PvpTimers {

    boolean isAbilityActive(Player player, AbilityType type);

    String abilityDynamicTimeLeft(Player player, AbilityType type);

    void activateAbility(Player player, AbilityType type, int delay, String message);

    void cancelAbility(Player player, AbilityType type);

    boolean isGlobalActive(Player player);

    String globalTimeLeft(Player player);

    void activateGlobal(Player player);

    void activateGlobal(Player player, int delay);

    void cancelGlobal(Player player);

    boolean isCooldownActive(Player player, String name);

    String cooldownTimeLeft(Player player, String name);

    String cooldownDynamicTimeLeft(Player player, String name);

    void activateCooldown(Player player, String name, int delay, String message, Runnable onExpire);

    void cancelCooldown(Player player, String name);

    boolean isEnderPearlActive(Player player);

    void activateEnderPearl(Player player);

    void reactivateEnderPearl(Player player);

    void cancelEnderPearl(Player player);

    boolean isPvpProtActive(Player player);

    void activateCombatTag(UUID uuid);

    boolean isArcherTagActive(Player player);

    void activateArcherTag(UUID uuid);

    void cancelArcherTag(Player player);

    boolean isWarmupActive(Player player, String className);

    String warmupTimeLeft(Player player, String className);

    String warmupScoreboardEntry(Player player, String className);

    String warmupPlaceholder();

    void activateWarmup(Player player, int delay, String className, Consumer<UUID> onExpire);

    void cancelWarmup(Player player, String className);
}
