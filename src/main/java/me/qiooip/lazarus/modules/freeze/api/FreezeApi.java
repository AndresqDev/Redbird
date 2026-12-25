package me.qiooip.lazarus.modules.freeze.api;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public interface FreezeApi {

    void toggleFreeze(CommandSender sender, Player target);

    void toggleFreezeAll(CommandSender sender);

    boolean isFrozen(Player player);
}
