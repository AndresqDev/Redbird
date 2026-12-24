package me.qiooip.lazarus.modules.deathban.api;

import me.qiooip.lazarus.modules.deathban.domain.BanTimeRule;

import java.util.List;

public interface DeathbanSettings {

    boolean enabled();

    boolean kitmapModeEnabled();

    boolean kitmapDisableDeathban();

    int defaultBanMinutes();

    List<BanTimeRule> banTimes();
}
