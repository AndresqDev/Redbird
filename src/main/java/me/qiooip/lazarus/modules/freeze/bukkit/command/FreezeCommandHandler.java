package me.qiooip.lazarus.modules.freeze.bukkit.command;

import me.qiooip.lazarus.modules.freeze.api.FreezeApi;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessage;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessages;
import me.qiooip.lazarus.modules.freeze.api.FreezeServer;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FreezeCommandHandler implements CommandHandler {

    private final FreezeApi api;
    private final FreezeMessages messages;
    private final FreezeServer server;

    public FreezeCommandHandler(FreezeApi api, FreezeMessages messages, FreezeServer server) {
        this.api = api;
        this.messages = messages;
        this.server = server;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission("lazarus.freeze")) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                FreezeMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(FreezeMessage.FREEZE_USAGE));
            return true;
        }

        Player target = this.server.getPlayer(args[0]);

        if(target == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                FreezeMessage.COMMANDS_PLAYER_NOT_ONLINE).replace("<player>", args[0]));
            return true;
        }

        if(sender != target && target.hasPermission("lazarus.freeze.bypass")) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                FreezeMessage.FREEZE_CAN_NOT_FREEZE_PLAYER).replace("<player>", target.getName()));
            return true;
        }

        this.api.toggleFreeze(sender, target);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission("lazarus.freeze")) {
            return new ArrayList<>();
        }

        return FreezeTabCompletion.completePlayers(sender, args);
    }
}
