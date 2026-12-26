package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.handlers.chat.ChatHandler;
import me.qiooip.lazarus.modules.dynamic.api.DynamicChat;
import me.qiooip.lazarus.utils.Color;
import org.bukkit.entity.Player;

public final class LegacyDynamicChat implements DynamicChat {

    @Override
    public String rankPrefix(Player player) {
        return Color.translate(ChatHandler.getInstance().getPrefix(player));
    }
}
