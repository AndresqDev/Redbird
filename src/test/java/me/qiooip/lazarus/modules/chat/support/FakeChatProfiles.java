package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatProfile;
import me.qiooip.lazarus.modules.chat.api.ChatProfiles;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeChatProfiles implements ChatProfiles {

    public final Map<Player, ChatProfile> profiles = new HashMap<>();
    public final List<Player> lookups = new ArrayList<>();

    public FakeChatProfile put(Player player) {
        FakeChatProfile profile = new FakeChatProfile();
        this.profiles.put(player, profile);
        return profile;
    }

    @Override
    public ChatProfile getProfile(Player player) {
        this.lookups.add(player);
        return this.profiles.get(player);
    }
}
