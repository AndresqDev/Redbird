package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.modules.eotw.api.EotwKoth;
import me.qiooip.lazarus.modules.eotw.api.EotwKoths;
import me.qiooip.lazarus.modules.koth.api.KothApi;

public final class LegacyEotwKoths implements EotwKoths {

    @Override
    public EotwKoth findKoth(String name) {
        KothApi manager = Lazarus.getInstance().getKothManager();
        KothData koth = manager.getKoth(name);

        return koth == null ? null : () -> manager.startKoth(koth);
    }

    @Override
    public void stopRunningKoth(String name) {
        KothApi manager = Lazarus.getInstance().getKothManager();
        RunningKoth koth = manager.getRunningKoth(name);

        if(koth != null) {
            manager.stopKoth(koth);
        }
    }
}
