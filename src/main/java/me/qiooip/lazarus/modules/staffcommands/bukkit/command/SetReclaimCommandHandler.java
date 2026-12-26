package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import me.qiooip.lazarus.modules.staffcommands.api.StaffUserdata;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class SetReclaimCommandHandler extends StaffCommand {

    private final StaffServer server;
    private final StaffFormatting formatting;
    private final StaffUserdata userdata;

    public SetReclaimCommandHandler(
        StaffMessages messages,
        StaffServer server,
        StaffFormatting formatting,
        StaffUserdata userdata
    ) {
        super(messages, "lazarus.setreclaim", false);
        this.server = Objects.requireNonNull(server, "server");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
        this.userdata = Objects.requireNonNull(userdata, "userdata");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(args.length < 2) {
            sender.sendMessage(this.messages.prefix() + this.messages.setReclaimUsage());
            return;
        }

        Player target = this.server.getPlayer(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        if(!this.formatting.isBoolean(args[1])) {
            sender.sendMessage(this.messages.prefix() + this.messages.setReclaimInvalidBoolean());
            return;
        }

        boolean reclaimUsed = this.userdata.setReclaimUsed(target, Boolean.parseBoolean(args[1]));

        sender.sendMessage(this.messages.prefix() + (reclaimUsed
            ? this.messages.setReclaimSetUsedMessage()
            : this.messages.setReclaimSetNotUsedMessage()).replace("<player>", target.getName()));
    }
}
