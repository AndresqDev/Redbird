package me.qiooip.lazarus.modules.freeze.bukkit.command;

import me.qiooip.lazarus.modules.freeze.api.FreezeApi;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessage;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public final class FreezeAllCommandHandler implements CommandHandler {

    private final FreezeApi api;
    private final FreezeMessages messages;

    public FreezeAllCommandHandler(FreezeApi api, FreezeMessages messages) {
        this.api = api;
        this.messages = messages;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission("lazarus.freezeall")) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                FreezeMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        this.api.toggleFreezeAll(sender);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission("lazarus.freezeall")) {
            return new ArrayList<>();
        }

        return FreezeTabCompletion.completePlayers(sender, args);
    }
}
