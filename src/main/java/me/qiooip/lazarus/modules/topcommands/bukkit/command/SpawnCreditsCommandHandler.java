package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsProfiles;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsServer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

public final class SpawnCreditsCommandHandler extends TopCommandHandler {

    private final TopCommandsServer server;
    private final TopCommandsProfiles profiles;
    private final TopCommandsFormatter formatter;

    public SpawnCreditsCommandHandler(
        TopCommandsMessages messages,
        TopCommandsScheduler scheduler,
        TopCommandsServer server,
        TopCommandsProfiles profiles,
        TopCommandsFormatter formatter
    ) {
        super(messages, scheduler, null, false, false);
        this.server = Objects.requireNonNull(server, "server");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        if(!sender.hasPermission("lazarus.spawncredits")) {
            if(args.length < 1 || !args[0].equalsIgnoreCase("check")) {
                this.sendLines(sender, this.messages.spawnCreditsPlayerUsage());
                return;
            }

            this.sendSpawnCreditsAmount(sender, args);
            return;
        }

        if(args.length >= 1 && args[0].equalsIgnoreCase("check")) {
            this.sendSpawnCreditsAmount(sender, args);
            return;
        }

        if(args.length < 3) {
            this.sendLines(sender, this.messages.spawnCreditsAdminUsage());
            return;
        }

        Player target = this.server.player(args[1]);
        if(!this.checkPlayer(sender, target, args[1])) return;

        if(!this.checkNumber(sender, this.formatter, args[2])) return;
        int newAmount = Math.abs(Integer.parseInt(args[2]));

        switch(args[0].toLowerCase()) {
            case "give":
            case "add": {
                this.modifyAmount(sender, target, 1, newAmount);
                return;
            }
            case "remove": {
                this.modifyAmount(sender, target, 2, newAmount);
                return;
            }
            case "set": {
                this.modifyAmount(sender, target, 3, newAmount);
                return;
            }
            default: {
                this.sendLines(sender, this.messages.spawnCreditsAdminUsage());
            }
        }
    }

    private void sendLines(CommandSender sender, List<String> lines) {
        for(String line : lines) {
            sender.sendMessage(line);
        }
    }

    private void sendSpawnCreditsAmount(CommandSender sender, String[] args) {
        Player target;

        if(args.length < 2) {
            if(!this.checkConsoleSender(sender)) return;
            target = (Player) sender;
        } else {
            target = this.server.player(args[1]);
            if(!this.checkPlayer(sender, target, args[1])) return;
        }

        TopCommandsProfiles.Profile profile = this.profiles.profile(target);
        String amount = String.valueOf(profile.spawnCredits());

        if(sender == target) {
            sender.sendMessage(this.messages.prefix() + this.messages.spawnCreditsAmountCheckSelf()
                .replace("<amount>", amount));
            return;
        }

        sender.sendMessage(this.messages.prefix() + this.messages.spawnCreditsAmountCheckOthers()
            .replace("<player>", target.getName())
            .replace("<amount>", amount));
    }

    private void modifyAmount(CommandSender sender, Player target, int action, int newAmount) {
        TopCommandsProfiles.Profile profile = this.profiles.profile(target);
        int amount = profile.spawnCredits();

        switch(action) {
            case 1: {
                profile.changeSpawnCredits(amount + newAmount);
                break;
            }
            case 2: {
                profile.changeSpawnCredits(Math.abs(amount - newAmount));
                break;
            }
            case 3: {
                profile.changeSpawnCredits(Math.abs(newAmount));
            }
        }

        int newSpawnCredits = profile.spawnCredits();

        sender.sendMessage(this.messages.prefix() + this.messages.spawnCreditsAmountChangedStaff()
            .replace("<player>", target.getName())
            .replace("<sender>", sender.getName())
            .replace("<amount>", String.valueOf(newSpawnCredits)));

        target.sendMessage(this.messages.prefix() + this.messages.spawnCreditsAmountChanged()
            .replace("<sender>", sender.getName())
            .replace("<amount>", String.valueOf(newSpawnCredits)));
    }
}
