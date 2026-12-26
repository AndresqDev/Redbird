package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsProfiles;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class FakeTopCommandsProfiles implements TopCommandsProfiles {

    public final Map<UUID, FakeProfile> profiles = new HashMap<>();
    public int calls;

    public FakeProfile addProfile(Player player, int spawnCredits) {
        FakeProfile profile = new FakeProfile(spawnCredits);
        this.profiles.put(player.getUniqueId(), profile);
        return profile;
    }

    public FakeProfile profileOf(Player player) {
        return this.profiles.get(player.getUniqueId());
    }

    @Override
    public Profile profile(Player player) {
        this.calls++;
        return this.profiles.get(player.getUniqueId());
    }

    public static final class FakeProfile implements Profile {

        public int spawnCredits;
        public int spawnCreditsCalls;
        public int changeCalls;

        public FakeProfile(int spawnCredits) {
            this.spawnCredits = spawnCredits;
        }

        public FakeProfile() {
        }

        @Override
        public int spawnCredits() {
            this.spawnCreditsCalls++;
            return this.spawnCredits;
        }

        @Override
        public void changeSpawnCredits(int value) {
            this.changeCalls++;
            this.spawnCredits = value;
        }
    }
}
