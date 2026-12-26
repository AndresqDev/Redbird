package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersFile;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FakeTimersPersistence implements TimersPersistence {

    private FakeTimersFile file;
    public int resetCalls;

    public FakeTimersPersistence() {
        this(new FakeTimersFile());
    }

    public FakeTimersPersistence(FakeTimersFile file) {
        this.file = file;
    }

    public FakeTimersFile fakeFile() {
        return this.file;
    }

    @Override
    public TimersFile file() {
        return this.file;
    }

    @Override
    public void reset() {
        this.resetCalls++;
        Map<String, Object> defaults = new LinkedHashMap<>();
        defaults.put("PvpProtTimer", new LinkedHashMap<>());
        defaults.put("AppleTimer", new LinkedHashMap<>());
        defaults.put("GAppleTimer", new LinkedHashMap<>());
        defaults.put("RankReviveTimer", new LinkedHashMap<>());
        defaults.put("EotwTimer", new LinkedHashMap<>());
        defaults.put("SotwTimer", new LinkedHashMap<>());
        defaults.put("KeySaleTimer", new LinkedHashMap<>());
        defaults.put("SaleTimer", new LinkedHashMap<>());
        defaults.put("PurgeTimer", new LinkedHashMap<>());
        defaults.put("FactionFreezeTimer", new LinkedHashMap<>());
        this.file = new FakeTimersFile(defaults);
    }
}
