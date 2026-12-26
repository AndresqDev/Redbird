package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffBroadcasts;
import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffSaleTimers;
import org.bukkit.command.CommandSender;

import java.util.Objects;

public final class SaleCommandHandler extends StaffCommand {

    private final StaffSaleTimers timers;
    private final StaffFormatting formatting;
    private final StaffBroadcasts broadcasts;

    public SaleCommandHandler(
        StaffMessages messages,
        StaffSaleTimers timers,
        StaffFormatting formatting,
        StaffBroadcasts broadcasts
    ) {
        super(messages, "lazarus.sale", false);
        this.timers = Objects.requireNonNull(timers, "timers");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(args.length < 2) {
            this.sendUsage(sender);
            return;
        }

        if(args.length == 2 && args[0].equalsIgnoreCase("stop")) {
            switch(args[1].toUpperCase()) {
                case "STORE": {
                    this.stopSaleTimer(sender, "Store");
                    return;
                }
                case "KEY": {
                    this.stopSaleTimer(sender, "Key");
                    return;
                }
                default: {
                    this.sendUsage(sender);
                    return;
                }
            }
        }

        if(args.length >= 3 && args[0].equalsIgnoreCase("start")) {
            switch(args[1].toUpperCase()) {
                case "STORE": {
                    this.startSaleTime(sender, "Store", args[2]);
                    return;
                }
                case "KEY": {
                    this.startSaleTime(sender, "Key", args[2]);
                    return;
                }
                default: this.sendUsage(sender);
            }
        }
    }

    private void startSaleTime(CommandSender sender, String name, String time) {
        if(this.timers.isActive(name)) {
            sender.sendMessage(this.messages.prefix() + this.messages.saleExceptionAlreadyRunning()
                .replace("<type>", name));
            return;
        }

        int duration = this.formatting.parseSeconds(time);

        if(duration == -1) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsInvalidDuration());
            return;
        }

        this.timers.activate(name, duration);

        this.broadcasts.sendMessage(this.messages.saleStarted()
            .replace("<type>", name)
            .replace("<time>", this.timers.timeLeft(name)));
    }

    private void stopSaleTimer(CommandSender sender, String name) {
        if(!this.timers.isActive(name)) {
            sender.sendMessage(this.messages.prefix() + this.messages.saleExceptionNotRunning()
                .replace("<type>", name));
            return;
        }

        this.timers.cancel(name);

        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.saleStopped()
            .replace("<type>", name)
            .replace("<player>", sender.getName()));
    }

    private void sendUsage(CommandSender sender) {
        for(String line : this.messages.saleUsage()) {
            sender.sendMessage(line);
        }
    }
}
