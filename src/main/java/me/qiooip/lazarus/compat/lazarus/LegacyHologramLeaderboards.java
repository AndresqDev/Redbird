package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.handlers.leaderboard.entry.UuidCacheEntry;
import me.qiooip.lazarus.hologram.type.LeaderboardHologramType;
import me.qiooip.lazarus.modules.hologram.api.HologramLeaderboards;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardEntry;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;

import java.util.ArrayList;
import java.util.List;

public final class LegacyHologramLeaderboards implements HologramLeaderboards {

    @Override
    public LeaderboardKind resolve(String parameter) {
        LeaderboardHologramType type = LeaderboardHologramType.getByName(parameter);
        return type == null ? null : LeaderboardKind.valueOf(type.name());
    }

    @Override
    public List<String> header(LeaderboardKind kind) {
        return legacy(kind).getHeader();
    }

    @Override
    public List<String> footer(LeaderboardKind kind) {
        return legacy(kind).getFooter();
    }

    @Override
    public String lineFormat(LeaderboardKind kind) {
        return legacy(kind).getLineFormat();
    }

    @Override
    public String emptyLineFormat() {
        return Language.HOLOGRAM_EMPTY_LINE_FORMAT;
    }

    @Override
    public List<LeaderboardEntry> entries(LeaderboardKind kind) {
        List<LeaderboardEntry> entries = new ArrayList<>();

        for(UuidCacheEntry<Integer> entry : legacy(kind).getLeaderboard()) {
            entries.add(new LeaderboardEntry(entry.getName(), entry.getValue()));
        }

        return entries;
    }

    private static LeaderboardHologramType legacy(LeaderboardKind kind) {
        return LeaderboardHologramType.valueOf(kind.name());
    }
}
