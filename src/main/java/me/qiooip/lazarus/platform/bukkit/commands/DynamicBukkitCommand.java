package me.qiooip.lazarus.platform.bukkit.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;

import java.util.List;

final class DynamicBukkitCommand extends BukkitCommand {

    private final CommandHandler handler;

    DynamicBukkitCommand(String name, List<String> aliases, CommandHandler handler) {
        super(name);
        this.setAliases(aliases);
        this.handler = handler;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        return this.handler.execute(sender, label, args);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) throws IllegalArgumentException {
        List<String> completions = this.handler.tabComplete(sender, alias, args);
        if (completions != null) {
            return completions;
        }
        return super.tabComplete(sender, alias, args);
    }
}
