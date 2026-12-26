package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpTimers;
import me.qiooip.lazarus.modules.timers.api.TimersPvpClass;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.abilities.AbilitiesTimer;
import me.qiooip.lazarus.timer.abilities.GlobalAbilitiesTimer;
import me.qiooip.lazarus.timer.cooldown.CooldownTimer;
import me.qiooip.lazarus.timer.scoreboard.PvpClassWarmupTimer;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.function.Consumer;

public final class LegacyPvpTimers implements PvpTimers {

    @Override
    public boolean isAbilityActive(Player player, AbilityType type) {
        return TimerManager.getInstance().getAbilitiesTimer().isActive(player, LegacyPvpTypes.abilityType(type));
    }

    @Override
    public String abilityDynamicTimeLeft(Player player, AbilityType type) {
        return TimerManager.getInstance().getAbilitiesTimer()
            .getDynamicTimeLeft(player, LegacyPvpTypes.abilityType(type));
    }

    @Override
    public void activateAbility(Player player, AbilityType type, int delay, String message) {
        TimerManager.getInstance().getAbilitiesTimer()
            .activate(player, LegacyPvpTypes.abilityType(type), delay, message);
    }

    @Override
    public void cancelAbility(Player player, AbilityType type) {
        TimerManager.getInstance().getAbilitiesTimer()
            .cancel(player, LegacyPvpTypes.abilityType(type));
    }

    @Override
    public boolean isGlobalActive(Player player) {
        return TimerManager.getInstance().getGlobalAbilitiesTimer().isActive(player);
    }

    @Override
    public String globalTimeLeft(Player player) {
        return TimerManager.getInstance().getGlobalAbilitiesTimer().getTimeLeft(player);
    }

    @Override
    public void activateGlobal(Player player) {
        TimerManager.getInstance().getGlobalAbilitiesTimer().activate(player);
    }

    @Override
    public void activateGlobal(Player player, int delay) {
        TimerManager.getInstance().getGlobalAbilitiesTimer().activate(player, delay);
    }

    @Override
    public void cancelGlobal(Player player) {
        TimerManager.getInstance().getGlobalAbilitiesTimer().cancel(player);
    }

    @Override
    public boolean isCooldownActive(Player player, String name) {
        return TimerManager.getInstance().getCooldownTimer().isActive(player, name);
    }

    @Override
    public String cooldownTimeLeft(Player player, String name) {
        return TimerManager.getInstance().getCooldownTimer().getTimeLeft(player, name);
    }

    @Override
    public String cooldownDynamicTimeLeft(Player player, String name) {
        return TimerManager.getInstance().getCooldownTimer().getDynamicTimeLeft(player, name);
    }

    @Override
    public void activateCooldown(Player player, String name, int delay, String message, Runnable onExpire) {
        CooldownTimer timer = TimerManager.getInstance().getCooldownTimer();
        if(onExpire == null) {
            timer.activate(player, name, delay, message);
        } else {
            timer.activate(player, name, delay, message, onExpire::run);
        }
    }

    @Override
    public void cancelCooldown(Player player, String name) {
        TimerManager.getInstance().getCooldownTimer().cancel(player, name);
    }

    @Override
    public boolean isEnderPearlActive(Player player) {
        return TimerManager.getInstance().getEnderPearlTimer().isActive(player);
    }

    @Override
    public void activateEnderPearl(Player player) {
        TimerManager.getInstance().getEnderPearlTimer().activate(player);
    }

    @Override
    public void reactivateEnderPearl(Player player) {
        TimerManager.getInstance().getEnderPearlTimer().reactivate(player);
    }

    @Override
    public void cancelEnderPearl(Player player) {
        TimerManager.getInstance().getEnderPearlTimer().cancel(player);
    }

    @Override
    public boolean isPvpProtActive(Player player) {
        return TimerManager.getInstance().getPvpProtTimer().isActive(player);
    }

    @Override
    public void activateCombatTag(UUID uuid) {
        TimerManager.getInstance().getCombatTagTimer().activate(uuid);
    }

    @Override
    public boolean isArcherTagActive(Player player) {
        return TimerManager.getInstance().getArcherTagTimer().isActive(player);
    }

    @Override
    public void activateArcherTag(UUID uuid) {
        TimerManager.getInstance().getArcherTagTimer().activate(uuid);
    }

    @Override
    public void cancelArcherTag(Player player) {
        TimerManager.getInstance().getArcherTagTimer().cancel(player);
    }

    @Override
    public boolean isWarmupActive(Player player, String className) {
        return TimerManager.getInstance().getPvpClassWarmupTimer().isActive(player, className);
    }

    @Override
    public String warmupTimeLeft(Player player, String className) {
        return TimerManager.getInstance().getPvpClassWarmupTimer().getTimeLeft(player, className);
    }

    @Override
    public String warmupScoreboardEntry(Player player, String className) {
        return TimerManager.getInstance().getPvpClassWarmupTimer().getScoreboardEntry(player, className);
    }

    @Override
    public String warmupPlaceholder() {
        return TimerManager.getInstance().getPvpClassWarmupTimer().getPlaceholder();
    }

    @Override
    public void activateWarmup(Player player, int delay, String className, Consumer<UUID> onExpire) {
        Lazarus.getInstance().getTimersModule().service().pvpClassWarmupTimer().activateWarmup(player, delay,
            new TimersPvpClass() {
                @Override
                public String name() {
                    return className;
                }

                @Override
                public void activate(UUID uuid) {
                    onExpire.accept(uuid);
                }
            });
    }

    @Override
    public void cancelWarmup(Player player, String className) {
        TimerManager.getInstance().getPvpClassWarmupTimer().cancel(player, className);
    }
}
