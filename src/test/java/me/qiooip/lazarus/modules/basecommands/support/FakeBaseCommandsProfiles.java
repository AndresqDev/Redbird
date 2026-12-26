package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsProfile;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsProfiles;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class FakeBaseCommandsProfiles implements BaseCommandsProfiles {

    public final Map<Player, Profile> profiles = new HashMap<>();
    public final List<Player> lookups = new ArrayList<>();
    public Location defaultLastLocation;

    @Override
    public BaseCommandsProfile profile(Player player) {
        this.lookups.add(player);
        return this.profiles.computeIfAbsent(player, key -> {
            Profile profile = new Profile();
            profile.lastLocation = this.defaultLastLocation;
            return profile;
        });
    }

    public Profile profileFor(Player player) {
        return (Profile) this.profile(player);
    }

    public static final class Profile implements BaseCommandsProfile {

        public Location lastLocation;
        public int lastLocationCalls;
        public final Set<UUID> ignoring = new HashSet<>();
        public final List<Player> added = new ArrayList<>();
        public final List<Player> removed = new ArrayList<>();

        @Override
        public Location lastLocation() {
            this.lastLocationCalls++;
            return this.lastLocation;
        }

        @Override
        public boolean isIgnoring(Player target) {
            return this.ignoring.contains(target.getUniqueId());
        }

        @Override
        public void addIgnoring(Player target) {
            this.added.add(target);
            this.ignoring.add(target.getUniqueId());
        }

        @Override
        public void removeIgnoring(Player target) {
            this.removed.add(target);
            this.ignoring.remove(target.getUniqueId());
        }
    }
}
