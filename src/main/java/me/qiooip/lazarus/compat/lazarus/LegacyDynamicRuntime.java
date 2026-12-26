package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.integration.spigot.CustomSpigotListener;
import me.qiooip.lazarus.integration.spigot.DefaultSpigotListener;
import me.qiooip.lazarus.modules.dynamic.api.DynamicRuntime;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyDynamicRuntime implements DynamicRuntime {

    @Override
    public void resetWeatherDurations() {
        Bukkit.getWorlds().forEach(world -> world.setWeatherDuration(0));
    }

    @Override
    public void installListeners() {
        try {
            if(NmsUtils.getInstance().isCustomSpigot()) {
                new CustomSpigotListener();
            } else {
                new DefaultSpigotListener();
            }
        } catch(NoSuchFieldException e) {
            new DefaultSpigotListener();
        }
    }

    @Override
    public boolean isSpigot18() {
        return NmsUtils.getInstance().isSpigot18();
    }

    @Override
    public void strikeLightningEffect(Player player, Location location) {
        NmsUtils.getInstance().strikeLightningEffect(player, location);
    }
}
