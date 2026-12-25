package me.qiooip.lazarus.modules.reboot.bukkit.command;

import me.qiooip.lazarus.modules.reboot.api.RebootApi;
import me.qiooip.lazarus.modules.reboot.api.RebootMessage;
import me.qiooip.lazarus.modules.reboot.api.RebootMessages;
import me.qiooip.lazarus.modules.reboot.api.RebootTime;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;

import java.util.List;

public final class RebootCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.reboot";

    private final RebootApi api;
    private final RebootMessages messages;
    private final RebootTime time;

    public RebootCommandHandler(RebootApi api, RebootMessages messages, RebootTime time) {
        this.api = api;
        this.messages = messages;
        this.time = time;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                RebootMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(args.length == 0) {
            this.sendUsage(sender);
            return true;
        }

        switch(args[0].toLowerCase()) {
            case "stop":
            case "cancel": {
                if(!this.api.isRebooting()) {
                    sender.sendMessage(this.messages.prefix() + this.messages.message(
                        RebootMessage.NOT_RUNNING));
                    return true;
                }

                this.api.cancelReboot();
                return true;
            }
            case "start": {
                if(args.length < 2) {
                    this.sendUsage(sender);
                    return true;
                }

                if(this.api.isRebooting()) {
                    sender.sendMessage(this.messages.prefix() + this.messages.message(
                        RebootMessage.ALREADY_RUNNING));
                    return true;
                }

                int duration = this.time.parseSeconds(args[1]);

                if(duration == -1) {
                    sender.sendMessage(this.messages.prefix() + this.messages.message(
                        RebootMessage.COMMANDS_INVALID_DURATION));
                    return true;
                }

                this.api.startReboot(duration);
                return true;
            }
            default: {
                this.sendUsage(sender);
                return true;
            }
        }
    }

    private void sendUsage(CommandSender sender) {
        for(String line : this.messages.usage()) {
            sender.sendMessage(line);
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
