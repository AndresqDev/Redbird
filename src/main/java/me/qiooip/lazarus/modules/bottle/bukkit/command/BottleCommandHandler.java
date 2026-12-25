package me.qiooip.lazarus.modules.bottle.bukkit.command;

import me.qiooip.lazarus.modules.bottle.api.BottleApi;
import me.qiooip.lazarus.modules.bottle.api.BottleFormatter;
import me.qiooip.lazarus.modules.bottle.api.BottleItems;
import me.qiooip.lazarus.modules.bottle.api.BottleMessage;
import me.qiooip.lazarus.modules.bottle.api.BottleMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class BottleCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.bottle";

    private final BottleApi api;
    private final BottleMessages messages;
    private final BottleItems items;
    private final BottleFormatter formatter;

    public BottleCommandHandler(
        BottleApi api,
        BottleMessages messages,
        BottleItems items,
        BottleFormatter formatter
    ) {
        this.api = api;
        this.messages = messages;
        this.items = items;
        this.formatter = formatter;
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

        Player player = (Player) sender;

        if(args.length == 0) {
            player.sendMessage(this.messages.prefix() + this.messages.message(BottleMessage.BOTTLE_USAGE));
            return true;
        }

        if(!this.formatter.isInteger(args[0])) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                BottleMessage.COMMANDS_INVALID_NUMBER));
            return true;
        }

        int level = Math.abs(Integer.parseInt(args[0]));
        ItemStack bottle = this.api.getBottle(player, level);

        if(bottle == null) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                BottleMessage.BOTTLE_NOT_ENOUGH_LEVELS).replace("<level>", String.valueOf(level)));
            return true;
        }

        player.setLevel(player.getLevel() - level);
        this.items.addToInventoryOrDrop(player, bottle);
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
