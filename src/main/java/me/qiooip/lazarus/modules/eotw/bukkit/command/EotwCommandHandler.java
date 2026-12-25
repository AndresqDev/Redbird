package me.qiooip.lazarus.modules.eotw.bukkit.command;

import me.qiooip.lazarus.modules.eotw.api.EotwApi;
import me.qiooip.lazarus.modules.eotw.api.EotwMessages;
import me.qiooip.lazarus.modules.eotw.api.EotwTime;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.List;
import java.util.Objects;

public final class EotwCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.eotw";

    private final EotwApi api;
    private final EotwMessages messages;
    private final EotwTime time;

    public EotwCommandHandler(EotwApi api, EotwMessages messages, EotwTime time) {
        this.api = Objects.requireNonNull(api, "api");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.time = Objects.requireNonNull(time, "time");
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.noPermission());
            return true;
        }

        if(args.length == 1 && "stop".equalsIgnoreCase(args[0])) {
            this.api.stopEotw(sender);
            return true;
        }

        if(args.length == 2 && "start".equalsIgnoreCase(args[0])) {
            if(!(sender instanceof ConsoleCommandSender)) {
                sender.sendMessage(this.messages.prefix() + this.messages.consoleOnly());
                return true;
            }

            int seconds = this.time.parseSeconds(args[1]);

            if(seconds == -1) {
                sender.sendMessage(this.messages.kitPrefix() + this.messages.invalidDuration());
                return true;
            }

            this.api.startPreEotwTask(sender, seconds);
            return true;
        }

        for(String line : this.messages.usage()) {
            sender.sendMessage(line);
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
