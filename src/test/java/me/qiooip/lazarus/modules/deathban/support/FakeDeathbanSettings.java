package me.qiooip.lazarus.modules.deathban.support;

import me.qiooip.lazarus.modules.deathban.api.DeathbanSettings;
import me.qiooip.lazarus.modules.deathban.domain.BanTimeRule;

import java.util.ArrayList;
import java.util.List;

public final class FakeDeathbanSettings implements DeathbanSettings {

    public boolean enabled = true;
    public boolean kitmapModeEnabled;
    public boolean kitmapDisableDeathban;
    public int defaultBanMinutes = 180;
    public final List<BanTimeRule> banTimes = new ArrayList<>();
    public RuntimeException banTimesFailure;
    public int banTimesCalls;

    public FakeDeathbanSettings addRule(int minutes, String permission) {
        this.banTimes.add(new BanTimeRule(minutes, permission));
        return this;
    }

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public boolean kitmapModeEnabled() {
        return this.kitmapModeEnabled;
    }

    @Override
    public boolean kitmapDisableDeathban() {
        return this.kitmapDisableDeathban;
    }

    @Override
    public int defaultBanMinutes() {
        return this.defaultBanMinutes;
    }

    @Override
    public List<BanTimeRule> banTimes() {
        this.banTimesCalls++;
        if(this.banTimesFailure != null) {
            throw this.banTimesFailure;
        }
        return new ArrayList<>(this.banTimes);
    }
}
