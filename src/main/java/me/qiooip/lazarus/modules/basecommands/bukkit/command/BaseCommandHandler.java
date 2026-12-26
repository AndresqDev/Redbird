package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsMessages;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

abstract class BaseCommandHandler implements CommandHandler {

    private final BaseCommandsContext context;
    private final String permission;
    private final boolean playersOnly;
    private final boolean async;

    BaseCommandHandler(BaseCommandsContext context, String permission, boolean playersOnly) {
        this(context, permission, playersOnly, false);
    }

    BaseCommandHandler(
        BaseCommandsContext context,
        String permission,
        boolean playersOnly,
        boolean async
    ) {
        this.context = context;
        this.permission = permission;
        this.playersOnly = playersOnly;
        this.async = async;
    }

    @Override
    public final boolean execute(CommandSender sender, String label, String[] args) {
        if(this.playersOnly && sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.message(BaseCommandMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        if(this.permission != null && !sender.hasPermission(this.permission)) {
            sender.sendMessage(this.message(BaseCommandMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(this.async) {
            this.context.async().async(() -> this.handle(sender, args));
        } else {
            this.handle(sender, args);
        }

        return true;
    }

    protected abstract void handle(CommandSender sender, String[] args);

    @Override
    public final List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(this.permission != null && !sender.hasPermission(this.permission)) {
            return Collections.emptyList();
        }
        return this.tabCompleteCommand(sender, alias, args);
    }

    protected List<String> tabCompleteCommand(CommandSender sender, String alias, String[] args) {
        return null;
    }

    protected final BaseCommandsContext context() {
        return this.context;
    }

    protected final BaseCommandsMessages messages() {
        return this.context.messages();
    }

    protected final String message(BaseCommandMessage message) {
        BaseCommandsMessages messages = this.context.messages();
        String prefix = messages.prefix();
        return prefix + messages.message(message);
    }

    protected final String message(BaseCommandMessage message, String... replacements) {
        BaseCommandsMessages messages = this.context.messages();
        String prefix = messages.prefix();
        String value = messages.message(message);

        for(int index = 0; index + 1 < replacements.length; index += 2) {
            value = value.replace(replacements[index], replacements[index + 1]);
        }

        return prefix + value;
    }

    protected final boolean checkConsoleSender(CommandSender sender) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.message(BaseCommandMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return false;
        }
        return true;
    }

    protected final boolean checkPlayer(CommandSender sender, Player player, String name) {
        if(player == null) {
            sender.sendMessage(this.message(BaseCommandMessage.COMMANDS_PLAYER_NOT_ONLINE, "<player>", name));
            return false;
        }
        return true;
    }

    protected final boolean checkNumber(CommandSender sender, String number) {
        if(!this.context.text().isInteger(number)) {
            sender.sendMessage(this.message(BaseCommandMessage.COMMANDS_INVALID_NUMBER));
            return false;
        }
        return true;
    }

    protected final boolean checkPermission(CommandSender sender, String permission) {
        if(!sender.hasPermission(permission)) {
            sender.sendMessage(this.message(BaseCommandMessage.COMMANDS_NO_PERMISSION));
            return false;
        }
        return true;
    }
}
