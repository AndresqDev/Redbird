package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatServer;
import org.bukkit.command.CommandSender;

public final class FakeChatServer implements ChatServer {

    public CommandSender console;
    public int calls;

    @Override
    public CommandSender consoleSender() {
        this.calls++;
        return this.console;
    }
}
