package me.qiooip.lazarus.modules.timers.engine;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import me.qiooip.lazarus.modules.timers.api.TimersAbility;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTask;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public class AbilitiesTimerCore extends PlayerTimerCore {

    private final Table<UUID, TimersAbility, TimersTask> cooldowns;
    private final Function<String, String> placeholderFunction;

    public AbilitiesTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings
    ) {
        super(executor, events, players, formatting, persistence, "AbilitiesTimer", 0, false);
        this.cooldowns = HashBasedTable.create();
        this.format(TimersTimeFormat.MILLIS_TO_SECONDS);
        this.placeholderFunction = settings.abilityPlaceholderFunction();
    }

    @Override
    public void disable() {
        this.cooldowns.values().forEach(future -> future.cancel(true));
        this.cooldowns.clear();
    }

    public void activateAbility(Player player, TimersAbility abilityType, int delay, String message) {
        this.activateAbility(player.getUniqueId(), abilityType, delay, message);
    }

    public void activateAbility(UUID uuid, TimersAbility abilityType, int delay, String message) {
        if(delay <= 0 || this.isAbilityActive(uuid, abilityType)) return;
        this.cooldowns.put(uuid, abilityType, this.scheduleExpiry(uuid, abilityType, delay, message));
    }

    public void cancelAbility(Player player, TimersAbility abilityType) {
        this.cancelAbility(player.getUniqueId(), abilityType);
    }

    public void cancelAbility(UUID uuid, TimersAbility abilityType) {
        if(!this.isAbilityActive(uuid, abilityType)) return;

        this.cooldowns.remove(uuid, abilityType).cancel(true);
    }

    public boolean isAbilityActive(Player player, TimersAbility abilityType) {
        return this.isAbilityActive(player.getUniqueId(), abilityType);
    }

    public boolean isAbilityActive(UUID uuid, TimersAbility abilityType) {
        return this.cooldowns.contains(uuid, abilityType);
    }

    public long getAbilityCooldown(Player player, TimersAbility abilityType) {
        return this.getAbilityCooldown(player.getUniqueId(), abilityType);
    }

    public long getAbilityCooldown(UUID uuid, TimersAbility abilityType) {
        return this.cooldowns.get(uuid, abilityType).getDelay(TimeUnit.MILLISECONDS);
    }

    public Map<String, String> getActiveAbilities(Player player) {
        if(this.placeholderFunction == null) {
            return null;
        }

        Set<Entry<TimersAbility, TimersTask>> cooldowns = this.cooldowns.row(player.getUniqueId()).entrySet();

        if(cooldowns.isEmpty()) {
            return null;
        }

        Map<String, String> abilityPlaceholders = new HashMap<>();

        for(Entry<TimersAbility, TimersTask> entries : cooldowns) {
            long remaining = entries.getValue().getDelay(TimeUnit.MILLISECONDS);

            if(remaining < 60_000L) {
                abilityPlaceholders.put(this.placeholderFunction.apply(entries.getKey().displayName()),
                    this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_SECONDS) + 's');
            } else {
                abilityPlaceholders.put(this.placeholderFunction.apply(entries.getKey().displayName()),
                    this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_MINUTES));
            }
        }

        return abilityPlaceholders;
    }

    public String getAbilityDynamicTimeLeft(Player player, TimersAbility abilityType) {
        long remaining = this.getAbilityCooldown(player, abilityType);

        if(remaining < 60_000L) {
            return this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_SECONDS) + 's';
        } else {
            return this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_MINUTES);
        }
    }

    private TimersTask scheduleExpiry(UUID uuid, TimersAbility abilityType, int delay, String message) {
        return this.executor.schedule(() -> {
            try {
                this.cooldowns.remove(uuid, abilityType);
                if(message == null) return;

                Player player = this.playersPort.getPlayer(uuid);
                if(player != null) player.sendMessage(message);
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }
}
