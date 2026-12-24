package me.qiooip.lazarus.modules.hologram.api;

import me.qiooip.lazarus.modules.hologram.domain.LeaderboardEntry;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;

import java.util.List;

public interface HologramLeaderboards {

    LeaderboardKind resolve(String parameter);

    List<String> header(LeaderboardKind kind);

    List<String> footer(LeaderboardKind kind);

    String lineFormat(LeaderboardKind kind);

    String emptyLineFormat();

    List<LeaderboardEntry> entries(LeaderboardKind kind);
}
