package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.DisplayServer;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PotionEffectEvent;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Executor;

public final class FakeDisplayServer implements DisplayServer {

    public final List<Player> online = new ArrayList<>();
    public int maxPlayers = 100;
    public boolean fullyEnabled = true;
    public Executor bukkitExecutor = Runnable::run;
    public PotionEffect potionEffect;

    @Override
    public Collection<? extends Player> onlinePlayers() {
        return this.online;
    }

    @Override
    public int maxPlayers() {
        return this.maxPlayers;
    }

    @Override
    public Executor bukkitExecutor() {
        return this.bukkitExecutor;
    }

    @Override
    public boolean fullyEnabled() {
        return this.fullyEnabled;
    }

    @Override
    public PotionEffect getPotionEffect(PotionEffectEvent event) {
        return this.potionEffect;
    }
}
