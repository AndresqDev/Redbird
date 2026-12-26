package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffReset;
import me.qiooip.lazarus.modules.staffcommands.api.StaffUserdata;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class HardResetCommandHandler extends StaffCommand {

    private static final List<String> TAB_COMPLETIONS = Collections.unmodifiableList(Arrays.asList(
        "playerfactions", "factionpoints", "userdata", "timers", "deathbans", "leaderboards", "all"));

    private final StaffReset reset;
    private final StaffUserdata userdata;

    public HardResetCommandHandler(StaffMessages messages, StaffReset reset, StaffUserdata userdata) {
        super(messages, "lazarus.hardreset", false);
        this.reset = Objects.requireNonNull(reset, "reset");
        this.userdata = Objects.requireNonNull(userdata, "userdata");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(!(sender instanceof ConsoleCommandSender)) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsForConsoleOnly());
            return;
        }

        if(args.length == 0) {
            this.sendUsage(sender);
            return;
        }

        switch(args[0].toLowerCase()) {
            case "playerfactions": {
                this.reset.log("&4===&c=============================================&4===");
                this.reset.deletePlayerFactionClaims();
                this.reset.deleteAllPlayerFactions();
                this.reset.log("&4===&c=============================================&4===");
                return;
            }
            case "factionpoints": {
                this.reset.log("&4===&c=============================================&4===");
                this.reset.resetPlayerFactionPoints();
                this.reset.log("&4===&c=============================================&4===");
                return;
            }
            case "userdata": {
                this.reset.log("&4===&c=============================================&4===");
                this.userdata.deleteAllUserdata();
                this.reset.log("&4===&c=============================================&4===");
                return;
            }
            case "timers": {
                this.reset.log("&4===&c=============================================&4===");
                this.reset.deleteAllTimers();
                this.reset.log("&4===&c=============================================&4===");
                return;
            }
            case "deathbans": {
                this.reset.log("&4===&c=============================================&4===");
                this.reset.deleteAllDeathbans();
                this.reset.log("&4===&c=============================================&4===");
                return;
            }
            case "leaderboards": {
                this.reset.log("&4===&c=============================================&4===");
                this.reset.deleteAllLeaderboards();
                this.reset.log("&4===&c=============================================&4===");
                return;
            }
            case "all": {
                this.reset.log("&4===&c=============================================&4===");
                this.reset.deletePlayerFactionClaims();
                this.reset.deleteAllPlayerFactions();
                this.userdata.deleteAllUserdata();
                this.reset.deleteAllDeathbans();
                this.reset.deleteAllLeaderboards();
                this.reset.deleteAllTimers();
                this.reset.log("&4===&c=============================================&4===");
                return;
            }
            default: {
                this.sendUsage(sender);
            }
        }
    }

    @Override
    protected List<String> tabCompleteCommand(CommandSender sender, String alias, String[] args) {
        if(args.length != 1 || !(sender instanceof ConsoleCommandSender)) {
            return new ArrayList<>();
        }

        List<String> completions = new ArrayList<>();

        for(String resetType : TAB_COMPLETIONS) {
            if(!resetType.startsWith(args[0].toLowerCase())) continue;

            completions.add(resetType);
        }

        return completions;
    }

    private void sendUsage(CommandSender sender) {
        for(String line : this.messages.hardResetUsage()) {
            sender.sendMessage(line);
        }
    }
}
