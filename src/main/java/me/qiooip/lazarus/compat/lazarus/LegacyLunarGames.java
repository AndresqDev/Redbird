package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.games.conquest.ZoneType;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.lunarclient.api.LunarConquestZone;
import me.qiooip.lazarus.modules.lunarclient.api.LunarGames;
import org.bukkit.Location;
import org.bukkit.World.Environment;

import java.util.Objects;

public final class LegacyLunarGames implements LunarGames {

    @Override
    public Location worldSpawn(Environment environment) {
        return Config.WORLD_SPAWNS.get(environment);
    }

    @Override
    public Location worldExit(Environment environment) {
        return Config.WORLD_EXITS.get(environment);
    }

    @Override
    public Location conquestZoneCenter(LunarConquestZone zone) {
        ConquestApi conquestManager = Lazarus.getInstance().getConquestManager();
        if(!conquestManager.isActive()) return null;

        RunningConquest runningConquest = conquestManager.getRunningConquest();
        return runningConquest.getCapzones().get(toZoneType(zone)).getCuboid().getCenterWithMinY();
    }

    @Override
    public Location dtcLocation() {
        DtcApi dtcManager = Lazarus.getInstance().getDtcManager();
        if(!dtcManager.isActive()) return null;

        return Objects.requireNonNull(dtcManager.getDtcData().getLocation(), "location");
    }

    private static ZoneType toZoneType(LunarConquestZone zone) {
        switch(zone) {
            case RED:
                return ZoneType.RED;
            case BLUE:
                return ZoneType.BLUE;
            case GREEN:
                return ZoneType.GREEN;
            case YELLOW:
                return ZoneType.YELLOW;
            default:
                throw new IllegalArgumentException(String.valueOf(zone));
        }
    }
}
