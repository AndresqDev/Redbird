package me.qiooip.lazarus.modules.sotw.bukkit.command;

import me.qiooip.lazarus.modules.sotw.api.SotwApi;
import me.qiooip.lazarus.modules.sotw.api.SotwMessages;
import me.qiooip.lazarus.modules.sotw.api.SotwScheduler;
import me.qiooip.lazarus.modules.sotw.api.SotwSettings;
import me.qiooip.lazarus.modules.sotw.api.SotwTime;
import me.qiooip.lazarus.modules.sotw.api.SotwTimers;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

public final class SotwCommandHandler implements CommandHandler {

    private static final String ADMIN_PERMISSION = "lazarus.sotw";
    private static final String ENABLE_PERMISSION = "lazarus.sotw.enable";

    private final SotwApi sotw;
    private final SotwTimers timers;
    private final SotwSettings settings;
    private final SotwScheduler scheduler;
    private final SotwMessages messages;
    private final SotwTime time;

    public SotwCommandHandler(
        SotwApi sotw,
        SotwTimers timers,
        SotwSettings settings,
        SotwScheduler scheduler,
        SotwMessages messages,
        SotwTime time
    ) {
        this.sotw = Objects.requireNonNull(sotw, "sotw");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.time = Objects.requireNonNull(time, "time");
    }

    private void sendUsage(CommandSender sender) {
        List<String> usage = sender.hasPermission(ADMIN_PERMISSION)
            ? this.messages.adminUsage() : this.messages.playerUsage();
        for(String line : usage) {
            sender.sendMessage(line);
        }
    }

    private void sendAdminUsage(CommandSender sender) {
        for(String line : this.messages.adminUsage()) {
            sender.sendMessage(line);
        }
    }

    private boolean checkPermission(CommandSender sender, String permission) {
        if(!sender.hasPermission(permission)) {
            sender.sendMessage(this.messages.prefix() + this.messages.noPermission());
            return false;
        }
        return true;
    }

    private boolean checkConsoleSender(CommandSender sender) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.forPlayersOnly());
            return false;
        }
        return true;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(args.length == 0) {
            this.sendUsage(sender);
            return true;
        }

        if(args.length == 1) {
            switch(args[0].toLowerCase()) {
                case "start":
                    if(!this.checkPermission(sender, ADMIN_PERMISSION)) return true;
                    this.sotw.startSotwTimer(sender, this.settings.defaultTimeMinutes() * 60);
                    return true;
                case "stop":
                    if(!this.checkPermission(sender, ADMIN_PERMISSION)) return true;
                    this.sotw.stopSotwTimer(sender);
                    return true;
                case "hideplayers":
                    if(!this.checkPermission(sender, ADMIN_PERMISSION)) return true;
                    this.scheduler.runAsync(() -> this.sotw.toggleSotwInvisibility(sender, null));
                    return true;
                case "enable":
                    if(!this.checkConsoleSender(sender) || !this.checkPermission(sender, ENABLE_PERMISSION)) return true;
                    this.sotw.enableSotwForPlayer((Player) sender);
                    return true;
                case "time":
                    if(!this.timers.isActive()) {
                        sender.sendMessage(this.messages.prefix() + this.messages.notRunning());
                        return true;
                    }
                    sender.sendMessage(this.messages.prefix() + this.messages.timeStatus()
                        .replace("<time>", this.timers.dynamicTimeLeft()));
                    return true;
                default:
                    this.sendUsage(sender);
                    return true;
            }
        }

        if(!this.checkPermission(sender, ADMIN_PERMISSION)) return true;

        if(args[0].equalsIgnoreCase("start")) {
            int time = this.time.parseSeconds(args[1]);

            if(time == -1) {
                sender.sendMessage(this.messages.kitPrefix() + this.messages.invalidDuration());
                return true;
            }

            this.sotw.startSotwTimer(sender, time);
        } else {
            this.sendAdminUsage(sender);
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
