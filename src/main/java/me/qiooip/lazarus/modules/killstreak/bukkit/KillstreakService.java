package me.qiooip.lazarus.modules.killstreak.bukkit;

import me.qiooip.lazarus.modules.killstreak.api.KillstreakApi;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakBroadcasts;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakCommands;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakMessage;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakMessages;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakProfiles;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakRewards;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class KillstreakService implements KillstreakApi, Listener {

    private final KillstreakSettings settings;
    private final KillstreakRewards rewards;
    private final KillstreakProfiles profiles;
    private final KillstreakCommands commands;
    private final KillstreakBroadcasts broadcasts;
    private final KillstreakMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private final Map<Integer, List<String>> killstreakRewards;
    private boolean listenerRegistered;

    public KillstreakService(
        KillstreakSettings settings,
        KillstreakRewards rewards,
        KillstreakProfiles profiles,
        KillstreakCommands commands,
        KillstreakBroadcasts broadcasts,
        KillstreakMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.rewards = Objects.requireNonNull(rewards, "rewards");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.commands = Objects.requireNonNull(commands, "commands");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.killstreakRewards = new HashMap<>();
    }

    public void start() {
        this.killstreakRewards.clear();
        this.killstreakRewards.putAll(this.rewards.load());
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        try {
            this.killstreakRewards.clear();
        } finally {
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }
        }
    }

    @Override
    public void checkKillerKillstreak(Player killer) {
        if(!this.settings.kitmapEnabled() || !this.settings.killstreakEnabled()) return;

        int killstreak = this.profiles.addKillstreak(killer);
        List<String> commands = this.killstreakRewards.get(killstreak);
        if(commands == null) return;

        commands.forEach(command -> this.commands.dispatchConsole(
            command.replace("<player>", killer.getName())));

        this.broadcasts.sendMessage(this.messages.message(
            KillstreakMessage.KITMAP_KILLSTREAK_MESSAGE)
            .replace("<player>", killer.getName())
            .replace("<amount>", String.valueOf(killstreak)));
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if(!this.settings.kitmapEnabled() || !this.settings.killstreakEnabled()) return;

        Player victim = event.getEntity();
        int killstreak = this.profiles.resetKillstreak(victim);

        if(killstreak > 0) {
            victim.sendMessage(this.messages.prefix() + this.messages.message(
                KillstreakMessage.KITMAP_KILLSTREAK_ON_DEATH)
                .replace("<amount>", String.valueOf(killstreak)));
        }

        Player killer = victim.getKiller();

        if(killer != null && victim != killer) {
            this.checkKillerKillstreak(killer);
        }
    }
}
