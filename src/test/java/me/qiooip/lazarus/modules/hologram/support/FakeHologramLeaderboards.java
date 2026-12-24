package me.qiooip.lazarus.modules.hologram.support;

import me.qiooip.lazarus.modules.hologram.api.HologramLeaderboards;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardEntry;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class FakeHologramLeaderboards implements HologramLeaderboards {

    public final Map<LeaderboardKind, List<String>> headers = new EnumMap<>(LeaderboardKind.class);
    public final Map<LeaderboardKind, List<String>> footers = new EnumMap<>(LeaderboardKind.class);
    public final Map<LeaderboardKind, String> lineFormats = new EnumMap<>(LeaderboardKind.class);
    public final Map<LeaderboardKind, List<LeaderboardEntry>> entries = new EnumMap<>(LeaderboardKind.class);
    public final Map<String, LeaderboardKind> parameterTypes = new HashMap<>();
    public final List<String> resolveQueries = new ArrayList<>();
    public String emptyLineFormat = "<empty><number>";

    public FakeHologramLeaderboards put(
        LeaderboardKind kind,
        List<String> header,
        String lineFormat,
        List<String> footer,
        LeaderboardEntry... entries
    ) {
        this.headers.put(kind, new ArrayList<>(header));
        this.footers.put(kind, new ArrayList<>(footer));
        this.lineFormats.put(kind, lineFormat);
        this.entries.put(kind, new ArrayList<>(Arrays.asList(entries)));
        return this;
    }

    public FakeHologramLeaderboards parameter(String parameter, LeaderboardKind kind) {
        this.parameterTypes.put(parameter.toLowerCase(Locale.ROOT), kind);
        return this;
    }

    @Override
    public LeaderboardKind resolve(String parameter) {
        this.resolveQueries.add(parameter);
        if(parameter == null) return null;
        return this.parameterTypes.get(parameter.toLowerCase(Locale.ROOT));
    }

    @Override
    public List<String> header(LeaderboardKind kind) {
        return this.headers.getOrDefault(kind, Collections.emptyList());
    }

    @Override
    public List<String> footer(LeaderboardKind kind) {
        return this.footers.getOrDefault(kind, Collections.emptyList());
    }

    @Override
    public String lineFormat(LeaderboardKind kind) {
        return this.lineFormats.getOrDefault(kind, "<number>:<player>:<value>");
    }

    @Override
    public String emptyLineFormat() {
        return this.emptyLineFormat;
    }

    @Override
    public List<LeaderboardEntry> entries(LeaderboardKind kind) {
        return new ArrayList<>(this.entries.getOrDefault(kind, Collections.emptyList()));
    }

    public void setEntries(LeaderboardKind kind, LeaderboardEntry... values) {
        this.entries.put(kind, new ArrayList<>(Arrays.asList(values)));
    }
}
