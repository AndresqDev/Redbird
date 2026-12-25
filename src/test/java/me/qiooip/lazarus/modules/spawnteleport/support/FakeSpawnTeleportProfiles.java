package me.qiooip.lazarus.modules.spawnteleport.support;

import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportProfiles;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class FakeSpawnTeleportProfiles implements SpawnTeleportProfiles {

    private final Map<Player, ProfileState> states = new HashMap<>();
    public int profileRequests;

    public void setCredits(Player player, int credits) {
        this.states.put(player, new ProfileState(credits));
    }

    public int credits(Player player) {
        ProfileState state = this.states.get(player);
        return state == null ? 0 : state.credits;
    }

    public int decrementCount(Player player) {
        ProfileState state = this.states.get(player);
        return state == null ? 0 : state.decrements;
    }

    @Override
    public Profile profile(Player player) {
        this.profileRequests++;
        ProfileState state = this.states.computeIfAbsent(player, key -> new ProfileState(0));
        return new Profile() {
            @Override
            public int spawnCredits() {
                return state.credits;
            }

            @Override
            public void decrementSpawnCredits() {
                state.credits--;
                state.decrements++;
            }
        };
    }

    private static final class ProfileState {

        private int credits;
        private int decrements;

        private ProfileState(int credits) {
            this.credits = credits;
        }
    }
}
