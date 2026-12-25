package me.qiooip.lazarus.modules.crowbar.bukkit.command;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarApi;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessage;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessages;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarServer;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public final class CrowbarCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.crowbar";

    private final CrowbarApi api;
    private final CrowbarMessages messages;
    private final CrowbarServer server;

    public CrowbarCommandHandler(CrowbarApi api, CrowbarMessages messages, CrowbarServer server) {
        this.api = api;
        this.messages = messages;
        this.server = server;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                CrowbarMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(args.length < 2 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                CrowbarMessage.CROWBAR_COMMAND_USAGE));
            return true;
        }

        Player target = this.server.getPlayer(args[1]);
        if(target == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                CrowbarMessage.COMMANDS_PLAYER_NOT_ONLINE).replace("<player>", args[1]));
            return true;
        }

        target.getInventory().addItem(this.api.getNewCrowbar());
        target.updateInventory();

        sender.sendMessage(this.messages.prefix() + this.messages.message(
            CrowbarMessage.CROWBAR_GAVE).replace("<player>", target.getName()));
        target.sendMessage(this.messages.prefix() + this.messages.message(
            CrowbarMessage.CROWBAR_RECEIVED));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
