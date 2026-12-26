package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.staffcommands.api.StaffUserdata;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;

import java.util.List;

public final class LegacyStaffCommandsUserdata implements StaffUserdata {

    @Override
    public List<String> lastDeaths(Player player) {
        return Lazarus.getInstance().getUserdataManager().getUserdata(player).getLastDeaths();
    }

    @Override
    public List<String> lastKills(Player player) {
        return Lazarus.getInstance().getUserdataManager().getUserdata(player).getLastKills();
    }

    @Override
    public boolean setReclaimUsed(Player player, boolean used) {
        Userdata userdata = Lazarus.getInstance().getUserdataManager().getUserdata(player);
        userdata.setReclaimUsed(used);
        return userdata.isReclaimUsed();
    }

    @Override
    public void deleteAllUserdata() {
        Lazarus.getInstance().getUserdataManager().deleteAllUserdata();
    }
}
