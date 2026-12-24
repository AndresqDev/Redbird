package me.qiooip.lazarus.platform.bukkit.commands;

import org.bukkit.command.CommandSender;

import java.util.List;

public interface CommandHandler {

    boolean execute(CommandSender sender, String label, String[] args);

    List<String> tabComplete(CommandSender sender, String alias, String[] args);
}
