package me.qiooip.lazarus.modules.deathban.bukkit.command;

import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessage;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessages;
import me.qiooip.lazarus.modules.deathban.api.DeathbanServer;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

public final class LivesCommand extends DeathbanCommandBase {

    public LivesCommand(DeathbanApi api, DeathbanMessages messages, DeathbanServer server) {
        super(api, messages, server);
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        this.server.runAsync(() -> this.run(sender, args));
        return true;
    }

    private void run(CommandSender sender, String[] args) {
        if(args.length == 1) {
            switch(args[0].toLowerCase()) {
                case "check": {
                    this.api.sendLivesCount(sender);
                    return;
                }
                case "add": {
                    if(!this.checkPermission(sender, "lazarus.lives.add")) return;
                    sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_ADD_USAGE));
                    return;
                }
                case "set": {
                    if(!this.checkPermission(sender, "lazarus.lives.set")) return;
                    sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_SET_USAGE));
                    return;
                }
                default: {
                    this.sendUsage(sender, this.messages.livesUsage());
                    return;
                }
            }
        }

        if(args.length == 2) {
            switch(args[0].toLowerCase()) {
                case "check": {
                    OfflinePlayer target = this.server.findOfflinePlayer(args[1]);
                    if(!this.checkOfflinePlayer(sender, target, args[1])) return;

                    this.api.sendLivesCount(sender, target);
                    return;
                }
                case "revive": {
                    OfflinePlayer target = this.server.findOfflinePlayer(args[1]);
                    if(!this.checkOfflinePlayer(sender, target, args[1])) return;

                    this.api.reviveUsingLives(sender, target);
                    return;
                }
                case "add": {
                    if(!this.checkPermission(sender, "lazarus.lives.add")) return;
                    sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_ADD_USAGE));
                    return;
                }
                case "set": {
                    if(!this.checkPermission(sender, "lazarus.lives.set")) return;
                    sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_SET_USAGE));
                    return;
                }
                default: {
                    this.sendUsage(sender, this.messages.livesUsage());
                    return;
                }
            }
        }

        if(args.length == 3) {
            switch(args[0].toLowerCase()) {
                case "send": {
                    OfflinePlayer target = this.server.findOfflinePlayer(args[1]);
                    if(!this.checkOfflinePlayer(sender, target, args[1])) return;

                    this.api.sendLives(sender, target, args[2]);
                    return;
                }
                case "add": {
                    if(!this.checkPermission(sender, "lazarus.lives.add")) return;

                    OfflinePlayer target = this.server.findOfflinePlayer(args[1]);
                    if(!this.checkOfflinePlayer(sender, target, args[1])) return;

                    this.api.changeLives(sender, target, args[2], true);
                    return;
                }
                case "set": {
                    if(!this.checkPermission(sender, "lazarus.lives.set")) return;

                    OfflinePlayer target = this.server.findOfflinePlayer(args[1]);
                    if(!this.checkOfflinePlayer(sender, target, args[1])) return;

                    this.api.changeLives(sender, target, args[2], false);
                    return;
                }
                default: {
                    this.sendUsage(sender, this.messages.livesUsage());
                    return;
                }
            }
        }

        this.sendUsage(sender, this.messages.livesUsage());
    }
}
