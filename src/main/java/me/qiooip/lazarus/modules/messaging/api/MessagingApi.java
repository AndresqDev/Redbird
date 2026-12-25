package me.qiooip.lazarus.modules.messaging.api;

import org.bukkit.entity.Player;

public interface MessagingApi {

    void sendMessage(Player sender, Player target, String message);

    void sendReplyMessage(Player sender, String message);

    void toggleSocialSpy(Player player);

    boolean isSocialSpying(Player player);

    void toggleMessages(Player player);

    void toggleSounds(Player player);
}
