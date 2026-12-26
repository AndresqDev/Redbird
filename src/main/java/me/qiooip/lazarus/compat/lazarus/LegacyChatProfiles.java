package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.chat.api.ChatProfile;
import me.qiooip.lazarus.modules.chat.api.ChatProfiles;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;

public final class LegacyChatProfiles implements ChatProfiles {

    @Override
    public ChatProfile getProfile(Player player) {
        return new LegacyChatProfile(Lazarus.getInstance().getUserdataManager().getUserdata(player));
    }

    private static final class LegacyChatProfile implements ChatProfile {

        private final Userdata userdata;

        private LegacyChatProfile(Userdata userdata) {
            this.userdata = userdata;
        }

        @Override
        public boolean isPublicChat() {
            return this.userdata.getSettings().isPublicChat();
        }

        @Override
        public boolean isIgnoring(Player player) {
            return this.userdata.isIgnoring(player);
        }
    }
}
