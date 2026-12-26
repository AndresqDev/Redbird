package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import me.qiooip.lazarus.modules.staffcommands.api.StaffUserdata;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

public final class LastKillsCommandHandler extends StaffCommand {

    private final StaffServer server;
    private final StaffUserdata userdata;
    private final StaffFormatting formatting;

    public LastKillsCommandHandler(
        StaffMessages messages,
        StaffServer server,
        StaffUserdata userdata,
        StaffFormatting formatting
    ) {
        super(messages, "lazarus.lastkills", false);
        this.server = Objects.requireNonNull(server, "server");
        this.userdata = Objects.requireNonNull(userdata, "userdata");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.lastKillsUsage());
            return;
        }

        Player target = this.server.getPlayer(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        List<String> kills = this.userdata.lastKills(target);

        if(kills.isEmpty()) {
            sender.sendMessage(this.messages.prefix() + this.messages.lastKillsNoKillsYet()
                .replace("<player>", target.getName()));
            return;
        }

        sender.sendMessage("");
        sender.sendMessage(this.messages.lastKillsHeaderFormat().replace("<player>", target.getName()));

        for(String kill : kills) {
            sender.sendMessage(this.messages.lastKillsKillMessageFormat()
                .replace("<killMessage>", this.formatting.translate(kill)));
        }

        sender.sendMessage("");
    }
}
