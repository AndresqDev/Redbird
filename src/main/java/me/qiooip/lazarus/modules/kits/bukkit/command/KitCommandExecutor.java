package me.qiooip.lazarus.modules.kits.bukkit.command;

import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.bukkit.KitData;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class KitCommandExecutor implements CommandHandler {

    private final KitCommandTarget target;
    private final KitMessages messages;
    private final String prefix;
    private final List<String> adminUsage;
    private final List<KitSubCommand> subCommands;

    public KitCommandExecutor(KitCommandTarget target, KitMessages messages) {
        this.target = target;
        this.messages = messages;
        this.prefix = messages.kitPrefix();
        this.adminUsage = messages.adminUsage();
        this.subCommands = new ArrayList<>();

        this.addSubCommand(new KitCreateCommand(target, messages));
        this.addSubCommand(new KitDelayCommand(target, messages));
        this.addSubCommand(new KitEditCommand(target, messages));
        this.addSubCommand(new KitGiveCommand(target, messages));
        this.addSubCommand(new KitListCommand(target, messages));
        this.addSubCommand(new KitRemoveCommand(target, messages));
    }

    private void addSubCommand(KitSubCommand command) {
        command.setPrefix(this.prefix);
        this.subCommands.add(command);
    }

    public void disable() {
        this.subCommands.clear();
    }

    private KitSubCommand getSubCommand(String name) {
        for (KitSubCommand sub : this.subCommands) {
            if (sub.getName().equalsIgnoreCase(name) || sub.getAliases().contains(name.toLowerCase())) {
                return sub;
            }
        }
        return null;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (args.length == 0) {
            if (sender.hasPermission("lazarus.kits.admin")) {
                this.adminUsage.forEach(sender::sendMessage);
                return true;
            }

            this.messages.playerUsage().forEach(sender::sendMessage);
            return true;
        }

        KitSubCommand sub = this.getSubCommand(args[0]);

        if (sub == null) {
            KitData kit = this.target.getKit(args[0]);

            if (kit != null && sender instanceof Player) {
                Player player = (Player) sender;
                this.target.giveKit(player, kit);
                return true;
            }

            if (kit != null && sender instanceof ConsoleCommandSender) {
                sender.sendMessage(this.prefix + this.messages.message(KitMessage.COMMANDS_FOR_PLAYERS_ONLY));
                return true;
            }

            sender.sendMessage(this.prefix + this.messages.message(KitMessage.DOESNT_EXISTS)
                .replace("<kit>", args[0]));
            return true;
        }

        if (sub.isForPlayersOnly() && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.prefix + this.messages.message(KitMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if (sub.getPermission() != null && !sender.hasPermission(sub.getPermission())) {
            sender.sendMessage(this.prefix + this.messages.message(KitMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        sub.execute(sender, Arrays.copyOfRange(args, 1, args.length));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if (args.length != 1) {
            return null;
        }

        List<String> completions = new ArrayList<>();

        for (KitSubCommand subCommand : this.subCommands) {
            if (!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if (subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
