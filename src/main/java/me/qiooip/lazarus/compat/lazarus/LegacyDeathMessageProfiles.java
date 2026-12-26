package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageProfiles;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LegacyDeathMessageProfiles implements DeathMessageProfiles {

    @Override
    public int playerKills(OfflinePlayer player) {
        return Lazarus.getInstance().getUserdataManager().getUserdata(player).getKills();
    }

    @Override
    public Integer killerKills(Player killer) {
        Userdata data = Lazarus.getInstance().getUserdataManager().getUserdata(killer);
        return data == null ? null : data.getKills();
    }

    @Override
    public boolean deathMessagesEnabled(Player player) {
        return Lazarus.getInstance().getUserdataManager().getUserdata(player)
            .getSettings().isDeathMessages();
    }

    @Override
    public List<Player> onlinePlayers() {
        return new ArrayList<>(org.bukkit.Bukkit.getOnlinePlayers());
    }
}
