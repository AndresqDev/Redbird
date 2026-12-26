package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsProfile;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsProfiles;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyBaseCommandsProfiles implements BaseCommandsProfiles {

    @Override
    public BaseCommandsProfile profile(Player player) {
        return new Profile(Lazarus.getInstance().getUserdataManager().getUserdata(player));
    }

    private static final class Profile implements BaseCommandsProfile {

        private final Userdata data;

        private Profile(Userdata data) {
            this.data = data;
        }

        @Override
        public Location lastLocation() {
            return this.data.getLastLocation();
        }

        @Override
        public boolean isIgnoring(Player target) {
            return this.data.isIgnoring(target);
        }

        @Override
        public void addIgnoring(Player target) {
            this.data.addIgnoring(target);
        }

        @Override
        public void removeIgnoring(Player target) {
            this.data.removeIgnoring(target);
        }
    }
}
