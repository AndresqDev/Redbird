package me.qiooip.lazarus.modules.salvage.bukkit.command;

import me.qiooip.lazarus.modules.salvage.api.SalvageApi;
import me.qiooip.lazarus.modules.salvage.api.SalvageItems;
import me.qiooip.lazarus.modules.salvage.api.SalvageMessage;
import me.qiooip.lazarus.modules.salvage.api.SalvageMessages;
import me.qiooip.lazarus.modules.salvage.api.SalvageServer;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class SalvageCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.salvage";

    private final SalvageApi api;
    private final SalvageMessages messages;
    private final SalvageItems items;
    private final SalvageServer server;

    public SalvageCommandHandler(
        SalvageApi api,
        SalvageMessages messages,
        SalvageItems items,
        SalvageServer server
    ) {
        this.api = api;
        this.messages = messages;
        this.items = items;
        this.server = server;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                SalvageMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                SalvageMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        Player player = (Player) sender;

        if(!this.items.isSalvageable(player.getItemInHand().getType())) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SalvageMessage.SALVAGE_NOT_SALVAGEABLE));
            return true;
        }

        this.api.handleSalvage(player);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return SalvageTabCompletion.completePlayers(sender, args, this.server.getOnlinePlayers());
    }
}
