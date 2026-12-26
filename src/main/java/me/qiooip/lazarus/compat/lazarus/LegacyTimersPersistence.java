package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.timers.api.TimersFile;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;

public final class LegacyTimersPersistence implements TimersPersistence {

    private ConfigFile configFile;

    @Override
    public TimersFile file() {
        return new LegacyTimersFile(this.configFile());
    }

    @Override
    public void reset() {
        this.configFile().getFile().delete();
        this.configFile = new ConfigFile("timers.yml");
    }

    public ConfigFile configFile() {
        if(this.configFile == null) {
            this.configFile = new ConfigFile("timers.yml");
        }
        return this.configFile;
    }
}
