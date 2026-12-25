package me.qiooip.lazarus.modules.bottle.bukkit.command;

import me.qiooip.lazarus.modules.bottle.api.BottleApi;
import me.qiooip.lazarus.modules.bottle.api.BottleMessage;
import me.qiooip.lazarus.modules.bottle.api.BottleMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FillBottleCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.fillbottle";

    private final BottleApi api;
    private final BottleMessages messages;

    public FillBottleCommandHandler(BottleApi api, BottleMessages messages) {
        this.api = api;
        this.messages = messages;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                BottleMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                BottleMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        this.api.fillWaterBottles((Player) sender);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return BottleTabCompletion.completePlayers(sender, args);
    }
}
