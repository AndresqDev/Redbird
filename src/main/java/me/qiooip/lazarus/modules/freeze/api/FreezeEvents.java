package me.qiooip.lazarus.modules.freeze.api;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public interface FreezeEvents {

    boolean fireFreeze(CommandSender sender, Player target, FreezeScope scope);

    boolean fireUnfreeze(CommandSender sender, Player target, FreezeScope scope);
}
