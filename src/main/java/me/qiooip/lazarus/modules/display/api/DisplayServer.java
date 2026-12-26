package me.qiooip.lazarus.modules.display.api;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.PotionEffectEvent;
import org.bukkit.potion.PotionEffect;

import java.util.Collection;
import java.util.concurrent.Executor;

public interface DisplayServer {

    Collection<? extends Player> onlinePlayers();

    int maxPlayers();

    Executor bukkitExecutor();

    boolean fullyEnabled();

    PotionEffect getPotionEffect(PotionEffectEvent event);
}
