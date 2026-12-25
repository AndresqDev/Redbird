package me.qiooip.lazarus.modules.eotw.support;

import me.qiooip.lazarus.modules.eotw.api.EotwFactions;

import java.util.ArrayList;
import java.util.List;

public final class FakeEotwFactions implements EotwFactions {

    public final List<Boolean> allRaidableCalls = new ArrayList<>();
    public final List<Boolean> spawnSafezoneCalls = new ArrayList<>();
    public final List<Boolean> spawnDeathbanCalls = new ArrayList<>();
    public final List<DtrReset> dtrResets = new ArrayList<>();

    @Override
    public void setAllRaidable(boolean raidable) {
        this.allRaidableCalls.add(raidable);
    }

    @Override
    public void setSpawnFactionState(boolean safezone, boolean deathban) {
        this.spawnSafezoneCalls.add(safezone);
        this.spawnDeathbanCalls.add(deathban);
    }

    @Override
    public void resetPlayerFactionDtr(String factionName, double dtr) {
        this.dtrResets.add(new DtrReset(factionName, dtr));
    }

    public static final class DtrReset {

        public final String factionName;
        public final double dtr;

        private DtrReset(String factionName, double dtr) {
            this.factionName = factionName;
            this.dtr = dtr;
        }
    }
}
