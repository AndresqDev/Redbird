package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.handlers.chat.ChatHandler;
import me.qiooip.lazarus.modules.messaging.api.MessagingPrefix;
import me.qiooip.lazarus.utils.Color;
import org.bukkit.entity.Player;

public final class LegacyMessagingPrefix implements MessagingPrefix {

    @Override
    public String prefix(Player player) {
        return Color.translate(ChatHandler.getInstance().getPrefix(player));
    }
}
