package me.qiooip.lazarus.modules.chat.api;

import org.bukkit.entity.Player;

public interface ChatProfile {

    boolean isPublicChat();

    boolean isIgnoring(Player player);
}
