package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.chat.api.ChatServer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

public final class LegacyChatServer implements ChatServer {

    @Override
    public CommandSender consoleSender() {
        return Bukkit.getConsoleSender();
    }
}
