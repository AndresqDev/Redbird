package me.qiooip.lazarus.modules.pvpprot.bukkit.command;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtMessages;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtTimers;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

public final class PvpProtCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.pvp";

    private final PvpProtTimers timers;
    private final PvpProtMessages messages;

    public PvpProtCommandHandler(PvpProtTimers timers, PvpProtMessages messages) {
        this.timers = Objects.requireNonNull(timers, "timers");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    private void sendUsage(CommandSender sender) {
        for(String line : this.messages.commandUsage()) {
            sender.sendMessage(line);
        }
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.forPlayersOnly());
            return true;
        }

        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.noPermission());
            return true;
        }

        if(args.length == 0) {
            this.sendUsage(sender);
            return true;
        }

        Player player = (Player) sender;

        switch(args[0].toLowerCase()) {
            case "enable": {
                if(!this.timers.isActive(player)) {
                    player.sendMessage(this.messages.prefix() + this.messages.commandNotActive());
                    return true;
                }

                this.timers.cancel(player);
                player.sendMessage(this.messages.prefix() + this.messages.commandProtectionDisabled());
                return true;
            }
            case "time": {
                if(!this.timers.isActive(player)) {
                    player.sendMessage(this.messages.prefix() + this.messages.commandNotActive());
                    return true;
                }

                player.sendMessage(this.messages.prefix() + this.messages.commandTimeStatus()
                    .replace("<time>", this.timers.dynamicTimeLeft(player)));
                return true;
            }
            default:
                this.sendUsage(player);
                return true;
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
