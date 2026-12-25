package me.qiooip.lazarus.modules.notes.bukkit.command;

import me.qiooip.lazarus.modules.notes.api.NotesApi;
import me.qiooip.lazarus.modules.notes.api.NotesMessage;
import me.qiooip.lazarus.modules.notes.api.NotesMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class NotesCommandHandler implements CommandHandler {

    private static final String PERMISSION = "lazarus.notes";

    private final NotesApi api;
    private final NotesMessages messages;

    public NotesCommandHandler(NotesApi api, NotesMessages messages) {
        this.api = api;
        this.messages = messages;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                NotesMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        if(args.length < 2) {
            this.messages.usageLines().forEach(sender::sendMessage);
            return true;
        }

        if(args.length == 2 && args[0].equalsIgnoreCase("check")) {
            Player target = Bukkit.getPlayer(args[1]);

            if(target == null) {
                sender.sendMessage(this.messages.prefix() + this.messages.message(
                    NotesMessage.COMMANDS_PLAYER_NOT_ONLINE).replace("<player>", args[1]));
                return true;
            }

            this.api.listNotes(sender, target);
            return true;
        }

        if(args.length == 3 && args[0].equalsIgnoreCase("remove")) {
            Player target = Bukkit.getPlayer(args[1]);

            if(target == null) {
                sender.sendMessage(this.messages.prefix() + this.messages.message(
                    NotesMessage.COMMANDS_PLAYER_NOT_ONLINE).replace("<player>", args[1]));
                return true;
            }

            this.api.removeNote(sender, target, args[2]);
            return true;
        }

        if(!args[0].equalsIgnoreCase("add")) {
            this.messages.usageLines().forEach(sender::sendMessage);
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);

        if(target == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                NotesMessage.COMMANDS_PLAYER_NOT_ONLINE).replace("<player>", args[1]));
            return true;
        }

        this.api.addNote(sender, target, args);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(!sender.hasPermission(PERMISSION)) {
            return new ArrayList<>();
        }

        return NotesTabCompletion.completePlayers(sender, args);
    }
}
