package me.qiooip.lazarus.modules.king.bukkit.command;

import me.qiooip.lazarus.modules.king.api.KingApi;
import me.qiooip.lazarus.modules.king.api.KingBroadcasts;
import me.qiooip.lazarus.modules.king.api.KingMessage;
import me.qiooip.lazarus.modules.king.api.KingMessages;
import me.qiooip.lazarus.modules.king.api.KingPlayers;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class KillTheKingCommandExecutor implements CommandHandler {

    private final KingMessages messages;
    private final String prefix;
    private final List<String> playerUsage;
    private final List<KingSubCommand> subCommands;

    public KillTheKingCommandExecutor(
        KingApi api,
        KingMessages messages,
        KingPlayers players,
        KingBroadcasts broadcasts
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.prefix = this.messages.prefix();
        this.playerUsage = Collections.singletonList(api.getKingLocationString());
        this.subCommands = new ArrayList<>();

        this.subCommands.add(new KillTheKingStartCommand(api, messages, this.prefix, players));
        this.subCommands.add(new KillTheKingStopCommand(api, messages, this.prefix, broadcasts));
    }

    public void disable() {
        this.subCommands.clear();
    }

    private KingSubCommand getSubCommand(String name) {
        for(KingSubCommand sub : this.subCommands) {
            if(sub.getName().equalsIgnoreCase(name) || sub.getAliases().contains(name.toLowerCase())) {
                return sub;
            }
        }
        return null;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(args.length == 0) {
            List<String> usage = sender.hasPermission("lazarus.killtheking.admin")
                ? this.messages.adminUsage() : this.playerUsage;
            usage.forEach(sender::sendMessage);
            return true;
        }

        KingSubCommand sub = this.getSubCommand(args[0]);

        if(sub == null) {
            sender.sendMessage(this.prefix + this.messages.message(KingMessage.COMMANDS_COMMAND_NOT_FOUND)
                .replace("<command>", args[0]));
            return true;
        }

        if(sub.getPermission() != null && !sender.hasPermission(sub.getPermission())) {
            sender.sendMessage(this.prefix + this.messages.message(KingMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        sub.execute(sender, Arrays.copyOfRange(args, 1, args.length));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(args.length != 1) {
            return null;
        }

        List<String> completions = new ArrayList<>();

        for(KingSubCommand subCommand : this.subCommands) {
            if(!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
