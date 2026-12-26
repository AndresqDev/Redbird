package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffPlayerTimer;
import me.qiooip.lazarus.modules.staffcommands.api.StaffPlayerTimers;
import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class TimerCommandHandler extends StaffCommand {

    private static final List<String> TIMER_NAMES = Collections.unmodifiableList(Arrays.asList(
        "APPLE", "COMBAT", "ENDERPEARL", "GAPPLE", "PVPPROT"));

    private final StaffServer server;
    private final StaffFormatting formatting;
    private final StaffPlayerTimers playerTimers;

    public TimerCommandHandler(
        StaffMessages messages,
        StaffServer server,
        StaffFormatting formatting,
        StaffPlayerTimers playerTimers
    ) {
        super(messages, "lazarus.timer", false);
        this.server = Objects.requireNonNull(server, "server");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
        this.playerTimers = Objects.requireNonNull(playerTimers, "playerTimers");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(args.length < 3) {
            sender.sendMessage(this.messages.prefix() + this.messages.timerUsage());
            return;
        }

        Player target = this.server.getPlayer(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        StaffPlayerTimer timer = this.playerTimers.byName(args[1]);

        if(timer == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.timerNotChangeable());
            return;
        }

        int duration = this.formatting.parseSeconds(args[2]);

        if(duration == -1) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsInvalidDuration());
            return;
        }

        if(timer.isActive(target)) {
            timer.cancel(target);
        }

        if(duration > 0) {
            if(timer.isPvpProt()) {
                timer.activatePvpProt(target, duration, target.getLocation());
            } else {
                timer.activate(target, duration);
            }
        }

        sender.sendMessage(this.messages.prefix() + this.messages.timerChangedSender()
            .replace("<player>", target.getName())
            .replace("<timer>", args[1].toLowerCase())
            .replace("<time>", args[2].toLowerCase()));

        String changed = this.messages.timerChanged();
        if(!changed.isEmpty()) {
            target.sendMessage(this.messages.prefix() + changed
                .replace("<timer>", args[1].toLowerCase())
                .replace("<time>", args[2].toLowerCase())
                .replace("<sender>", sender.getName()));
        }
    }

    @Override
    protected List<String> tabCompleteCommand(CommandSender sender, String alias, String[] args) {
        if(args.length != 2 || !sender.hasPermission("lazarus.timer")) {
            return null;
        }

        List<String> completions = new ArrayList<>();

        for(String timerName : TIMER_NAMES) {
            if(!timerName.startsWith(args[1].toUpperCase())) continue;

            completions.add(timerName);
        }

        return completions;
    }
}
