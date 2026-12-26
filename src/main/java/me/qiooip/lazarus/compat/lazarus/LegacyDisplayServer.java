package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.utils.ServerUtils;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PotionEffectEvent;
import org.bukkit.potion.PotionEffect;

import java.util.Collection;
import java.util.concurrent.Executor;

public final class LegacyDisplayServer implements DisplayServer {

    @Override
    public Collection<? extends Player> onlinePlayers() {
        return Bukkit.getOnlinePlayers();
    }

    @Override
    public int maxPlayers() {
        return Bukkit.getMaxPlayers();
    }

    @Override
    public Executor bukkitExecutor() {
        return NmsUtils.getInstance().getBukkitExecutor();
    }

    @Override
    public boolean fullyEnabled() {
        return Lazarus.getInstance().isFullyEnabled();
    }

    @Override
    public PotionEffect getPotionEffect(PotionEffectEvent event) {
        return ServerUtils.getEffect(event);
    }
}
