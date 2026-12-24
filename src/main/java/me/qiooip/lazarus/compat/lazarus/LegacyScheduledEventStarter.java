package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.KothManager;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEventOutcome;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEventStarter;
import org.bukkit.Bukkit;

public final class LegacyScheduledEventStarter implements ScheduledEventStarter {

    @Override
    public boolean kothExists(String name) {
        return Lazarus.getInstance().getKothManager().getKoth(name) != null;
    }

    @Override
    public ScheduledEventOutcome start(String eventName, int dtcCoreBreaks) {
        if(eventName.equalsIgnoreCase("Conquest")) {
            Lazarus.getInstance().getConquestManager().startConquest(Bukkit.getConsoleSender());
            return ScheduledEventOutcome.STARTED;
        }

        if(eventName.equalsIgnoreCase("DTC")) {
            Lazarus.getInstance().getDtcManager().startDtc(Bukkit.getConsoleSender(), dtcCoreBreaks);
            return ScheduledEventOutcome.STARTED;
        }

        if(eventName.equalsIgnoreCase("EnderDragon")) {
            Lazarus.getInstance().getEnderDragonManager().startEnderDragon(Bukkit.getConsoleSender());
            return ScheduledEventOutcome.STARTED;
        }

        KothManager manager = Lazarus.getInstance().getKothManager();

        if(manager.isMaxRunningKothsReached()) {
            return ScheduledEventOutcome.KOTH_MAX_REACHED;
        }

        KothData koth = manager.getKoth(eventName);

        if(koth != null) {
            manager.startKoth(koth);
            return ScheduledEventOutcome.STARTED;
        }

        return ScheduledEventOutcome.KOTH_NOT_FOUND;
    }
}
