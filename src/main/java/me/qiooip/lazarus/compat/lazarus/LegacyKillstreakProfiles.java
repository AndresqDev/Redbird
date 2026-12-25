package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakProfiles;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;

public final class LegacyKillstreakProfiles implements KillstreakProfiles {

    @Override
    public int addKillstreak(Player player) {
        Userdata userdata = Lazarus.getInstance().getUserdataManager().getUserdata(player);
        userdata.addKillstreak();
        return userdata.getKillstreak();
    }

    @Override
    public int resetKillstreak(Player player) {
        return Lazarus.getInstance().getUserdataManager().getUserdata(player).resetKillstreak();
    }
}
