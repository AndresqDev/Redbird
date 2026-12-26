package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsProfiles;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;

public final class LegacyTopCommandsProfiles implements TopCommandsProfiles {

    @Override
    public Profile profile(Player player) {
        Userdata userdata = Lazarus.getInstance().getUserdataManager().getUserdata(player);
        return new Profile() {
            @Override
            public int spawnCredits() {
                return userdata.getSpawnCredits();
            }

            @Override
            public void changeSpawnCredits(int value) {
                userdata.changeSpawnCredits(value);
            }
        };
    }
}
