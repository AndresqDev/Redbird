package me.qiooip.lazarus.modules.kits.bukkit.command;

import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

abstract class KitSubCommand {

    protected final KitMessages messages;

    private final String name;
    private final List<String> aliases;
    private final String permission;
    private final boolean forPlayersOnly;
    private String prefix;

    KitSubCommand(KitMessages messages, String name, String permission, boolean forPlayersOnly) {
        this.messages = messages;
        this.name = name;
        this.aliases = new ArrayList<>();
        this.permission = permission;
        this.forPlayersOnly = forPlayersOnly;
    }

    public String getName() {
        return this.name;
    }

    public List<String> getAliases() {
        return this.aliases;
    }

    public String getPermission() {
        return this.permission;
    }

    public boolean isForPlayersOnly() {
        return this.forPlayersOnly;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    protected boolean checkPlayer(CommandSender sender, Player player, String name) {
        if (player == null) {
            sender.sendMessage(this.prefix + this.messages.message(KitMessage.COMMANDS_PLAYER_NOT_ONLINE)
                .replace("<player>", name));
            return false;
        }
        return true;
    }

    public abstract void execute(CommandSender sender, String[] args);
}
