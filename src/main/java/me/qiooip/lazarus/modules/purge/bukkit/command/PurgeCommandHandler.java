package me.qiooip.lazarus.modules.purge.bukkit.command;

import me.qiooip.lazarus.modules.purge.api.PurgeApi;
import me.qiooip.lazarus.modules.purge.api.PurgeDurationParser;
import me.qiooip.lazarus.modules.purge.api.PurgeMessage;
import me.qiooip.lazarus.modules.purge.api.PurgeMessages;
import me.qiooip.lazarus.modules.purge.api.PurgeServer;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public final class PurgeCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.purge";

    private final PurgeApi api;
    private final PurgeMessages messages;
    private final PurgeDurationParser durationParser;
    private final PurgeServer server;

    public PurgeCommandHandler(
        PurgeApi api,
        PurgeMessages messages,
        PurgeDurationParser durationParser,
        PurgeServer server
    ) {
        this.api = api;
        this.messages = messages;
        this.durationParser = durationParser;
        this.server = server;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                PurgeMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(args.length == 1 && "stop".equalsIgnoreCase(args[0])) {
            this.api.stopPurge(sender);
            return true;
        }

        if(args.length == 3 && "start".equalsIgnoreCase(args[0])) {
            int initialDelay = this.durationParser.parseSeconds(args[1]);
            int purgeDuration = this.durationParser.parseSeconds(args[2]);

            if(initialDelay == -1 || purgeDuration == -1) {
                sender.sendMessage(this.messages.kitPrefix() + this.messages.message(
                    PurgeMessage.COMMANDS_INVALID_DURATION));
                return true;
            }

            this.api.startPrePurgeTask(sender, initialDelay, purgeDuration);
            return true;
        }

        for(String line : this.messages.commandUsage()) {
            sender.sendMessage(line);
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return PurgeTabCompletion.completePlayers(sender, args, this.server.getOnlinePlayers());
    }
}
