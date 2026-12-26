package me.qiooip.lazarus.modules.subclaim.bukkit.command;

import me.qiooip.lazarus.modules.subclaim.api.SubclaimMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Objects;

public final class SubclaimCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.subclaim";

    private final SubclaimMessages messages;

    public SubclaimCommandHandler(SubclaimMessages messages) {
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.noPermission());
            return true;
        }

        for(String line : this.messages.commandMessage()) {
            sender.sendMessage(line);
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
