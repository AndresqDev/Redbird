package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffBroadcasts;
import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import org.bukkit.command.CommandSender;

import java.util.Objects;

public final class SetSlotsCommandHandler extends StaffCommand {

    private final StaffFormatting formatting;
    private final StaffServer server;
    private final StaffBroadcasts broadcasts;

    public SetSlotsCommandHandler(
        StaffMessages messages,
        StaffFormatting formatting,
        StaffServer server,
        StaffBroadcasts broadcasts
    ) {
        super(messages, "lazarus.setslots", false);
        this.formatting = Objects.requireNonNull(formatting, "formatting");
        this.server = Objects.requireNonNull(server, "server");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.setSlotsUsage());
            return;
        }

        if(!this.formatting.isInteger(args[0])) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsInvalidNumber());
            return;
        }

        int amount = Math.abs(Integer.parseInt(args[0]));

        this.server.changeServerSlots(amount);

        for(String line : this.messages.setSlotsMessage()) {
            this.broadcasts.sendMessage(line
                .replace("<number>", String.valueOf(amount))
                .replace("<player>", sender.getName()));
        }
    }
}
