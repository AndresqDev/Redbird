package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.handlers.chat.ChatHandler;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimChatPrefix;
import me.qiooip.lazarus.utils.Color;
import org.bukkit.entity.Player;

public final class LegacyReclaimChatPrefix implements ReclaimChatPrefix {

    @Override
    public String rankPrefix(Player player) {
        return Color.translate(ChatHandler.getInstance().getPrefix(player));
    }
}
