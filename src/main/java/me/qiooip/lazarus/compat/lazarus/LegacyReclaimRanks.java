package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimRanks;
import me.qiooip.lazarus.modules.reclaim.domain.ReclaimRank;
import me.qiooip.lazarus.utils.Color;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public final class LegacyReclaimRanks implements ReclaimRanks {

    @Override
    public List<ReclaimRank> loadRanks() {
        ConfigurationSection section = Lazarus.getInstance().getConfig()
            .getSection("RECLAIM_COMMAND");
        List<ReclaimRank> ranks = new ArrayList<>();

        section.getKeys(false).forEach(key -> {
            String rankName = Color.translate(section.getString(key + ".RANK_NAME", ""));
            String permission = section.getString(key + ".PERMISSION");
            List<String> commands = section.getStringList(key + ".COMMANDS");

            ranks.add(new ReclaimRank(rankName, permission, commands));
        });

        return ranks;
    }
}
