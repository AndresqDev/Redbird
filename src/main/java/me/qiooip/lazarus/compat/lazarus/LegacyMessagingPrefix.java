package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.chat.api.ChatApi;
import me.qiooip.lazarus.modules.messaging.api.MessagingPrefix;
import me.qiooip.lazarus.utils.Color;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class LegacyMessagingPrefix implements MessagingPrefix {

    private final ChatApi chat;

    public LegacyMessagingPrefix(ChatApi chat) {
        this.chat = Objects.requireNonNull(chat, "chat");
    }

    @Override
    public String prefix(Player player) {
        return Color.translate(this.chat.prefix(player));
    }
}
