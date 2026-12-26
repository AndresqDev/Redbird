package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.display.api.DisplayProfiles;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;

public final class LegacyDisplayProfiles implements DisplayProfiles {

    @Override
    public Userdata getUserdata(Player player) {
        return Lazarus.getInstance().getUserdataManager().getUserdata(player);
    }
}
