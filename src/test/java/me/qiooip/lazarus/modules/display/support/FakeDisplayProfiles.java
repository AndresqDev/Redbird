package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.DisplayProfiles;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class FakeDisplayProfiles implements DisplayProfiles {

    public final Map<Player, Userdata> userdata = new HashMap<>();

    @Override
    public Userdata getUserdata(Player player) {
        return this.userdata.get(player);
    }
}
