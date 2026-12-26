package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import me.qiooip.lazarus.modules.staffcommands.api.StaffUserdata;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

public final class LastDeathsCommandHandler extends StaffCommand {

    private final StaffServer server;
    private final StaffUserdata userdata;
    private final StaffFormatting formatting;

    public LastDeathsCommandHandler(
        StaffMessages messages,
        StaffServer server,
        StaffUserdata userdata,
        StaffFormatting formatting
    ) {
        super(messages, "lazarus.lastdeaths", false);
        this.server = Objects.requireNonNull(server, "server");
        this.userdata = Objects.requireNonNull(userdata, "userdata");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.lastDeathsUsage());
            return;
        }

        Player target = this.server.getPlayer(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        List<String> deaths = this.userdata.lastDeaths(target);

        if(deaths.isEmpty()) {
            sender.sendMessage(this.messages.prefix() + this.messages.lastDeathsNoDeathsYet()
                .replace("<player>", target.getName()));
            return;
        }

        sender.sendMessage("");
        sender.sendMessage(this.messages.lastDeathsHeaderFormat().replace("<player>", target.getName()));

        for(String death : deaths) {
            sender.sendMessage(this.messages.lastDeathsDeathMessageFormat()
                .replace("<deathMessage>", this.formatting.translate(death)));
        }

        sender.sendMessage("");
    }
}
