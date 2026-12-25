package me.qiooip.lazarus.modules.goldenapple.bukkit.command;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessage;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessages;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleServer;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleTimers;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class GoldenAppleCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.goldenapple";

    private final GoldenAppleMessages messages;
    private final GoldenAppleTimers timers;
    private final GoldenAppleServer server;

    public GoldenAppleCommandHandler(
        GoldenAppleMessages messages,
        GoldenAppleTimers timers,
        GoldenAppleServer server
    ) {
        this.messages = messages;
        this.timers = timers;
        this.server = server;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                GoldenAppleMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                GoldenAppleMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        Player player = (Player) sender;

        if(!this.timers.isNormalActive(player) && !this.timers.isEnchantedActive(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                GoldenAppleMessage.GOLDEN_APPLE_NO_COOLDOWNS));
            return true;
        }

        if(this.timers.isNormalActive(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                GoldenAppleMessage.NORMAL_APPLE_COMMAND_MESSAGE).replace("<time>",
                this.timers.normalTimeLeft(player)));
        }

        if(this.timers.isEnchantedActive(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                GoldenAppleMessage.ENCHANTED_APPLE_COMMAND_MESSAGE).replace("<time>",
                this.timers.enchantedDynamicTimeLeft(player)));
        }

        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return GoldenAppleTabCompletion.completePlayers(sender, args, this.server.getOnlinePlayers());
    }
}
