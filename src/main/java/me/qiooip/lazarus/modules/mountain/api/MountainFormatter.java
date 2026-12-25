package me.qiooip.lazarus.modules.mountain.api;

import me.qiooip.lazarus.games.mountain.MountainData;

public interface MountainFormatter {

    String formatRespawnTime(int seconds);

    String formatPlaceholders(MountainData mountain, String message);
}
