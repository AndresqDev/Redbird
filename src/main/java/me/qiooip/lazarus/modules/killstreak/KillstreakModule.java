package me.qiooip.lazarus.modules.killstreak;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakApi;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakBroadcasts;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakCommands;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakMessages;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakProfiles;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakRewards;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakSettings;
import me.qiooip.lazarus.modules.killstreak.bukkit.KillstreakService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

public final class KillstreakModule implements Module, KillstreakApi {

    private final KillstreakService service;

    public KillstreakModule(
        KillstreakSettings settings,
        KillstreakRewards rewards,
        KillstreakProfiles profiles,
        KillstreakCommands commands,
        KillstreakBroadcasts broadcasts,
        KillstreakMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new KillstreakService(settings, rewards, profiles, commands, broadcasts,
            messages, listenerRegistrar);
    }

    @Override
    public String name() {
        return "killstreak";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void checkKillerKillstreak(Player killer) {
        this.service.checkKillerKillstreak(killer);
    }
}
