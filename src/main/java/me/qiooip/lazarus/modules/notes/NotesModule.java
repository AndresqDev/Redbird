package me.qiooip.lazarus.modules.notes;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.notes.api.NotesApi;
import me.qiooip.lazarus.modules.notes.api.NotesBroadcasts;
import me.qiooip.lazarus.modules.notes.api.NotesFormatter;
import me.qiooip.lazarus.modules.notes.api.NotesMessages;
import me.qiooip.lazarus.modules.notes.bukkit.NotesService;
import me.qiooip.lazarus.modules.notes.bukkit.command.NotesCommandHandler;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class NotesModule implements Module, NotesApi {

    private final NotesService service;
    private final NotesMessages messages;
    private final CommandRegistrar commandRegistrar;

    public NotesModule(
        ProfilesApi profiles,
        NotesMessages messages,
        NotesFormatter formatter,
        NotesBroadcasts broadcasts,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new NotesService(profiles, messages, formatter, broadcasts, listenerRegistrar);
    }

    @Override
    public String name() {
        return "notes";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("notes", Collections.emptyList(),
            new NotesCommandHandler(this, this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void addNote(CommandSender sender, Player target, String[] args) {
        this.service.addNote(sender, target, args);
    }

    @Override
    public void removeNote(CommandSender sender, Player target, String id) {
        this.service.removeNote(sender, target, id);
    }

    @Override
    public void listNotes(CommandSender sender, Player target) {
        this.service.listNotes(sender, target);
    }
}
