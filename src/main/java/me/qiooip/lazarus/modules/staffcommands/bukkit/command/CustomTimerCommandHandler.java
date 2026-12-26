package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffCustomTimers;
import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import org.bukkit.command.CommandSender;

import java.util.Objects;

public final class CustomTimerCommandHandler extends StaffCommand {

    private final StaffCustomTimers timers;
    private final StaffFormatting formatting;

    public CustomTimerCommandHandler(
        StaffMessages messages,
        StaffCustomTimers timers,
        StaffFormatting formatting
    ) {
        super(messages, "lazarus.customtimer", false);
        this.timers = Objects.requireNonNull(timers, "timers");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(args.length == 0) {
            this.sendUsage(sender);
            return;
        }

        if(args.length < 4) {
            if(args[0].equalsIgnoreCase("list")) {
                this.timers.listActiveTimers(sender);
                return;
            }

            if(args.length >= 2 && (args[0].equalsIgnoreCase("cancel") || args[0].equalsIgnoreCase("stop"))) {
                if(this.timers.cancel(sender, args[1])) return;

                sender.sendMessage(this.messages.prefix() + this.messages.customTimerNotRunning()
                    .replace("<name>", args[1]));
                return;
            }

            this.sendUsage(sender);
            return;
        }

        if(args[0].equalsIgnoreCase("start")) {
            int duration = this.formatting.parseSeconds(args[args.length - 1]);

            if(duration == -1) {
                sender.sendMessage(this.messages.prefix() + this.messages.commandsInvalidDuration());
                return;
            }

            this.timers.activate(sender, args, duration);
            return;
        }

        this.sendUsage(sender);
    }

    private void sendUsage(CommandSender sender) {
        for(String line : this.messages.customTimerUsage()) {
            sender.sendMessage(line);
        }
    }
}
