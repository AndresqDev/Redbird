package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsClock;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsPlugin;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import org.bukkit.command.CommandSender;

import java.util.Objects;

public final class LazarusCommandHandler extends TopCommandHandler {

    private final TopCommandsPlugin plugin;
    private final TopCommandsClock clock;

    public LazarusCommandHandler(
        TopCommandsMessages messages,
        TopCommandsScheduler scheduler,
        TopCommandsPlugin plugin,
        TopCommandsClock clock
    ) {
        super(messages, scheduler, null, false, false);
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        if(args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            this.sendPluginInfo(sender);
            return;
        }

        if(!sender.hasPermission("lazarus.reload")) {
            this.sendPluginInfo(sender);
            return;
        }

        this.reloadConfigs(sender);
    }

    private void sendPluginInfo(CommandSender sender) {
        sender.sendMessage(this.plugin.color("&4&m---&8&m------------------------------------&4&m---"));
        sender.sendMessage(this.plugin.color(" &7Lazarus core made by: &cqIooIp"));
        sender.sendMessage(this.plugin.color(" &7Plugin version: &c" + this.plugin.version()));
        sender.sendMessage(this.plugin.color("&4&m---&8&m------------------------------------&4&m---"));
    }

    private void reloadConfigs(CommandSender sender) {
        long startTime = this.clock.currentTimeMillis();

        this.plugin.reloadConfigs();

        sender.sendMessage(this.messages.prefix() + this.messages.pluginReloadMessage()
            .replace("<time>", String.valueOf(this.clock.currentTimeMillis() - startTime)));
    }
}
