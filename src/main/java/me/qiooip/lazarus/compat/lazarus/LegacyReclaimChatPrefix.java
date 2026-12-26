package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.chat.api.ChatApi;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimChatPrefix;
import me.qiooip.lazarus.utils.Color;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class LegacyReclaimChatPrefix implements ReclaimChatPrefix {

    private final ChatApi chat;

    public LegacyReclaimChatPrefix(ChatApi chat) {
        this.chat = Objects.requireNonNull(chat, "chat");
    }

    @Override
    public String rankPrefix(Player player) {
        return Color.translate(this.chat.prefix(player));
    }
}
