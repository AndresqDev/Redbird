package me.qiooip.lazarus.modules.deathban.bukkit.command;

import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessage;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessages;
import me.qiooip.lazarus.modules.deathban.api.DeathbanServer;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

public final class DeathbanCommand extends DeathbanCommandBase {

    public DeathbanCommand(DeathbanApi api, DeathbanMessages messages, DeathbanServer server) {
        super(api, messages, server);
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission("lazarus.deathban")) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        this.server.runAsync(() -> this.run(sender, args));
        return true;
    }

    private void run(CommandSender sender, String[] args) {
        if(args.length < 2) {
            this.sendUsage(sender, this.messages.deathbanCommandUsage());
            return;
        }

        if(args[0].equalsIgnoreCase("check")) {
            OfflinePlayer target = this.server.findOfflinePlayer(args[1]);
            if(!this.checkOfflinePlayer(sender, target, args[1])) return;

            this.api.checkStatus(sender, target);
            return;
        }

        if(args[0].equalsIgnoreCase("revive")) {
            OfflinePlayer target = this.server.findOfflinePlayer(args[1]);
            if(!this.checkOfflinePlayer(sender, target, args[1])) return;

            this.api.revivePlayer(sender, target);
            return;
        }

        this.sendUsage(sender, this.messages.deathbanCommandUsage());
    }
}
