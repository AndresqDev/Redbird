package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveRanks;
import me.qiooip.lazarus.modules.rankrevive.domain.RankReviveRank;
import me.qiooip.lazarus.utils.Color;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public final class LegacyRankReviveRanks implements RankReviveRanks {

    @Override
    public List<RankReviveRank> loadRanks() {
        ConfigurationSection section = Lazarus.getInstance().getConfig()
            .getSection("RANK_REVIVE_COMMAND");
        List<RankReviveRank> ranks = new ArrayList<>();

        for(String key : section.getKeys(false)) {
            ranks.add(new RankReviveRank(
                Color.translate(section.getString(key + ".RANK_NAME", "")),
                section.getString(key + ".PERMISSION"),
                section.getInt(key + ".COOLDOWN")));
        }

        return ranks;
    }
}
