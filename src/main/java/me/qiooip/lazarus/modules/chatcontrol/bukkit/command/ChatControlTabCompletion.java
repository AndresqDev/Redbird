package me.qiooip.lazarus.modules.chatcontrol.bukkit.command;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class ChatControlTabCompletion {

    private ChatControlTabCompletion() {
    }

    static List<String> completePlayers(CommandSender sender, String[] args) {
        if(args.length == 0) {
            return new ArrayList<>();
        }

        String prefix = args[args.length - 1];
        Player viewer = sender instanceof Player ? (Player) sender : null;
        List<String> completions = new ArrayList<>();

        for(Player online : Bukkit.getOnlinePlayers()) {
            if(viewer != null && !viewer.canSee(online)) continue;

            String name = online.getName();
            if(!StringUtil.startsWithIgnoreCase(name, prefix)) continue;

            completions.add(name);
        }

        Collections.sort(completions, String.CASE_INSENSITIVE_ORDER);
        return completions;
    }
}
