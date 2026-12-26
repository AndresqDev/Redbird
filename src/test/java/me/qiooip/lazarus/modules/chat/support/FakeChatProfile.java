package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatProfile;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FakeChatProfile implements ChatProfile {

    public boolean publicChat = true;
    public final Set<Player> ignoring = new HashSet<>();
    public final List<Player> ignoredChecks = new ArrayList<>();
    public int publicChatCalls;
    public int ignoringCalls;

    @Override
    public boolean isPublicChat() {
        this.publicChatCalls++;
        return this.publicChat;
    }

    @Override
    public boolean isIgnoring(Player player) {
        this.ignoringCalls++;
        this.ignoredChecks.add(player);
        return this.ignoring.contains(player);
    }
}
