package me.qiooip.lazarus.modules.dragon.bukkit.command;

import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.api.DragonBroadcasts;
import me.qiooip.lazarus.modules.dragon.api.DragonFormatter;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;
import me.qiooip.lazarus.modules.dragon.api.DragonSettings;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class DragonCommandExecutor implements CommandHandler {

    private final DragonMessages messages;
    private final String prefix;
    private final List<DragonSubCommand> subCommands;

    public DragonCommandExecutor(
        DragonApi api,
        DragonMessages messages,
        DragonBroadcasts broadcasts,
        DragonSettings settings,
        DragonFormatter formatter,
        Supplier<LootApi> lootApi
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.prefix = this.messages.prefix();
        this.subCommands = new ArrayList<>();

        this.subCommands.add(new DragonInfoCommand(api, messages, settings, formatter));
        this.subCommands.add(new DragonLootCommand(lootApi));
        this.subCommands.add(new DragonSetHealthCommand(api, messages, broadcasts, formatter, this.prefix));
        this.subCommands.add(new DragonSetSpawnCommand(api, messages, formatter));
        this.subCommands.add(new DragonStartCommand(api, messages));
        this.subCommands.add(new DragonStopCommand(api, messages, broadcasts));
        this.subCommands.add(new DragonTeleportCommand(api, messages));
    }

    public void disable() {
        this.subCommands.clear();
    }

    private DragonSubCommand getSubCommand(String name) {
        for(DragonSubCommand sub : this.subCommands) {
            if(sub.getName().equalsIgnoreCase(name) || sub.getAliases().contains(name.toLowerCase())) {
                return sub;
            }
        }
        return null;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(args.length == 0) {
            List<String> usage = sender.hasPermission("lazarus.enderdragon.admin")
                ? this.messages.adminUsage() : this.messages.playerUsage();
            usage.forEach(sender::sendMessage);
            return true;
        }

        DragonSubCommand sub = this.getSubCommand(args[0]);

        if(sub == null) {
            sender.sendMessage(this.prefix + this.messages.message(DragonMessage.COMMANDS_COMMAND_NOT_FOUND)
                .replace("<command>", args[0]));
            return true;
        }

        if(sub.isForPlayersOnly() && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.prefix + this.messages.message(DragonMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(sub.getPermission() != null && !sender.hasPermission(sub.getPermission())) {
            sender.sendMessage(this.prefix + this.messages.message(DragonMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        sub.execute(sender, Arrays.copyOfRange(args, 1, args.length));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(args.length != 1) {
            return null;
        }

        List<String> completions = new ArrayList<>();

        for(DragonSubCommand subCommand : this.subCommands) {
            if(!subCommand.getName().startsWith(args[0].toLowerCase())) continue;
            if(subCommand.getPermission() != null && !sender.hasPermission(subCommand.getPermission())) continue;

            completions.add(subCommand.getName());
        }

        return completions;
    }
}
