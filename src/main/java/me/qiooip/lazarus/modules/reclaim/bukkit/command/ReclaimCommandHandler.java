package me.qiooip.lazarus.modules.reclaim.bukkit.command;

import me.qiooip.lazarus.modules.reclaim.api.ReclaimApi;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessage;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessages;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimServer;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public final class ReclaimCommandHandler implements CommandHandler {

    private final ReclaimApi api;
    private final ReclaimMessages messages;
    private final ReclaimServer server;

    public ReclaimCommandHandler(ReclaimApi api, ReclaimMessages messages, ReclaimServer server) {
        this.api = api;
        this.messages = messages;
        this.server = server;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                ReclaimMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        this.api.performCommand((Player) sender);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return ReclaimTabCompletion.completePlayers(sender, args, this.server.getOnlinePlayers());
    }
}
