package me.qiooip.lazarus.modules.mountain.support;

import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.modules.mountain.api.MountainFormatter;

public final class FakeMountainFormatter implements MountainFormatter {

    @Override
    public String formatRespawnTime(int seconds) {
        return "T" + seconds;
    }

    @Override
    public String formatPlaceholders(MountainData mountain, String message) {
        return message.replace("<mountain>", "M" + mountain.getId())
            .replace("<id>", String.valueOf(mountain.getId()));
    }
}
