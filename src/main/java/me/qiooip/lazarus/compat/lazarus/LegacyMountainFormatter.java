package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.games.Placeholder;
import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.modules.mountain.api.MountainFormatter;
import me.qiooip.lazarus.utils.StringUtils;
import me.qiooip.lazarus.utils.StringUtils.FormatType;

public final class LegacyMountainFormatter implements MountainFormatter {

    @Override
    public String formatRespawnTime(int seconds) {
        return StringUtils.formatTime(seconds, FormatType.SECONDS_TO_MINUTES);
    }

    @Override
    public String formatPlaceholders(MountainData mountain, String message) {
        return Placeholder.MountainReplacer.parse(mountain, message);
    }
}
