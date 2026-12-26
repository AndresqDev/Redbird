package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.dynamic.api.DynamicProfiles;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;

public final class LegacyDynamicProfiles implements DynamicProfiles {

    @Override
    public void updateLastLocation(Player player) {
        Userdata data = Lazarus.getInstance().getUserdataManager().getUserdata(player);
        if(data != null) {
            data.setLastLocation(player.getLocation());
        }
    }

    @Override
    public void updateDeathStats(Player player, String deathMessage) {
        Userdata userdata = Lazarus.getInstance().getUserdataManager().getUserdata(player);
        userdata.setLastLocation(player.getLocation());
        userdata.updateDeathStats(deathMessage);
    }

    @Override
    public void updateKillStats(Player killer, String deathMessage) {
        Lazarus.getInstance().getUserdataManager().getUserdata(killer).updateKillStats(deathMessage);
    }
}
