package me.qiooip.lazarus.modules.notes.api;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public interface NotesApi {

    void addNote(CommandSender sender, Player target, String[] args);

    void removeNote(CommandSender sender, Player target, String id);

    void listNotes(CommandSender sender, Player target);
}
