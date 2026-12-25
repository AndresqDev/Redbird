package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncement;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncements;
import me.qiooip.lazarus.utils.Color;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public final class LegacyRankAnnouncements implements RankAnnouncements {

    @Override
    public List<RankAnnouncement> load() {
        List<RankAnnouncement> announcements = new ArrayList<>();
        ConfigurationSection section = Lazarus.getInstance().getConfig()
            .getSection("ONLINE_RANK_ANNOUNCER");

        section.getKeys(false).forEach(key -> {
            String permission = section.getString(key + ".PERMISSION");
            String rankPrefix = Color.translate(section.getString(key + ".RANK_PREFIX"));
            announcements.add(new RankAnnouncement(permission, rankPrefix));
        });

        return announcements;
    }
}
