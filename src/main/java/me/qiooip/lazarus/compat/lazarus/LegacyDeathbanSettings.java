package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.deathban.api.DeathbanSettings;
import me.qiooip.lazarus.modules.deathban.domain.BanTimeRule;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public final class LegacyDeathbanSettings implements DeathbanSettings {

    @Override
    public boolean enabled() {
        return Config.DEATHBAN_ENABLED;
    }

    @Override
    public boolean kitmapModeEnabled() {
        return Config.KITMAP_MODE_ENABLED;
    }

    @Override
    public boolean kitmapDisableDeathban() {
        return Config.KITMAP_MODE_DISABLE_DEATHBAN;
    }

    @Override
    public int defaultBanMinutes() {
        return Config.DEATHBAN_DEFAULT_BAN_TIME;
    }

    @Override
    public List<BanTimeRule> banTimes() {
        ConfigurationSection section = Lazarus.getInstance().getConfig().getSection("DEATHBAN.BAN_TIMES");
        List<BanTimeRule> rules = new ArrayList<>();

        section.getKeys(false).forEach(time -> rules.add(
            new BanTimeRule(Integer.parseInt(time), section.getString(time))));

        return rules;
    }
}
