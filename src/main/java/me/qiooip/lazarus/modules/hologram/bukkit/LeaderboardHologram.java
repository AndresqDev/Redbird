package me.qiooip.lazarus.modules.hologram.bukkit;

import me.qiooip.lazarus.modules.hologram.api.HologramLeaderboards;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardEntry;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;
import org.bukkit.Location;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class LeaderboardHologram extends Hologram {

    private LeaderboardKind leaderboardType;
    private final transient AtomicBoolean update;

    public LeaderboardHologram() {
        this.update = new AtomicBoolean();
    }

    public LeaderboardHologram(int id, Location location, LeaderboardKind leaderboardType, HologramLeaderboards leaderboards) {
        super(id, location);

        this.leaderboardType = leaderboardType;
        this.update = new AtomicBoolean();

        this.createHologramLines(leaderboards);
    }

    public LeaderboardKind getLeaderboardType() {
        return this.leaderboardType;
    }

    public AtomicBoolean getUpdate() {
        return this.update;
    }

    public void updateHologramLines(HologramLeaderboards leaderboards) {
        int headerEnds = leaderboards.header(this.leaderboardType).size();
        int index = 1;
        List<LeaderboardEntry> entries = leaderboards.entries(this.leaderboardType);

        for(LeaderboardEntry entry : entries) {
            this.updateMessage(headerEnds++, leaderboards.lineFormat(this.leaderboardType)
                .replace("<number>", String.valueOf(index++))
                .replace("<player>", entry.getName())
                .replace("<value>", String.valueOf(entry.getValue())));
        }

        this.update.set(true);
    }

    @Override
    public void createHologramLines(HologramLeaderboards leaderboards) {
        this.entries.clear();
        Location lineLocation = this.location.clone();

        for(String line : leaderboards.header(this.leaderboardType)) {
            this.addEntry(line, lineLocation = this.getLineLocation(lineLocation));
        }

        int index = 1;

        for(LeaderboardEntry entry : leaderboards.entries(this.leaderboardType)) {
            lineLocation = this.getLineLocation(lineLocation);

            this.addEntry(leaderboards.lineFormat(this.leaderboardType)
                .replace("<number>", String.valueOf(index++))
                .replace("<player>", entry.getName())
                .replace("<value>", String.valueOf(entry.getValue())), lineLocation);
        }

        if(index < 10) {
            for(int i = index; i <= 10; i++) {
                lineLocation = this.getLineLocation(lineLocation);

                this.addEntry(leaderboards.emptyLineFormat()
                    .replace("<number>", String.valueOf(i)), lineLocation);
            }
        }

        for(String line : leaderboards.footer(this.leaderboardType)) {
            this.addEntry(line, lineLocation = this.getLineLocation(lineLocation));
        }
    }
}
