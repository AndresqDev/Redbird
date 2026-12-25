package me.qiooip.lazarus.modules.notes.bukkit;

import me.qiooip.lazarus.modules.notes.api.NotesApi;
import me.qiooip.lazarus.modules.notes.api.NotesBroadcasts;
import me.qiooip.lazarus.modules.notes.api.NotesFormatter;
import me.qiooip.lazarus.modules.notes.api.NotesMessage;
import me.qiooip.lazarus.modules.notes.api.NotesMessages;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Objects;
import java.util.stream.IntStream;

public final class NotesService implements NotesApi, Listener {

    private final ProfilesApi profiles;
    private final NotesMessages messages;
    private final NotesFormatter formatter;
    private final NotesBroadcasts broadcasts;
    private final ListenerRegistrar listenerRegistrar;

    private boolean listenerRegistered;

    public NotesService(
        ProfilesApi profiles,
        NotesMessages messages,
        NotesFormatter formatter,
        NotesBroadcasts broadcasts,
        ListenerRegistrar listenerRegistrar
    ) {
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @Override
    public void addNote(CommandSender sender, Player target, String[] args) {
        String note = this.formatter.joinArray(args, " ", 3);

        Userdata data = this.profiles.getUserdata(target);
        data.getNotes().add(note);

        sender.sendMessage(this.messages.prefix() + this.messages.message(NotesMessage.NOTES_COMMAND_NOTE_ADDED)
            .replace("<player>", target.getName()));
    }

    @Override
    public void removeNote(CommandSender sender, Player target, String id) {
        if(!this.formatter.isInteger(id)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                NotesMessage.COMMANDS_INVALID_NUMBER));
            return;
        }

        Userdata data = this.profiles.getUserdata(target);

        if(data.getNotes().isEmpty()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                NotesMessage.NOTES_COMMAND_NO_NOTES).replace("<player>", target.getName()));
            return;
        }

        int noteId = Math.abs(Integer.parseInt(id));

        if((data.getNotes().size() < noteId) || (noteId == 0)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                NotesMessage.NOTES_COMMAND_NOTE_DOESNT_EXIST).replace("<id>", String.valueOf(noteId)));
            return;
        }

        data.getNotes().remove(noteId - 1);

        sender.sendMessage(this.messages.prefix() + this.messages.message(
            NotesMessage.NOTES_COMMAND_NOTE_REMOVED).replace("<id>", String.valueOf(noteId)));
    }

    @Override
    public void listNotes(CommandSender sender, Player target) {
        Userdata data = this.profiles.getUserdata(target);

        if(data.getNotes().isEmpty()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                NotesMessage.NOTES_COMMAND_NO_NOTES).replace("<player>", target.getName()));
            return;
        }

        sender.sendMessage("");
        sender.sendMessage(this.messages.prefix() + this.messages.message(NotesMessage.NOTES_COMMAND_MESSAGE)
            .replace("<player>", target.getName()));

        IntStream.rangeClosed(1, data.getNotes().size()).forEach(i ->
            sender.sendMessage(this.messages.message(NotesMessage.NOTES_COMMAND_FORMAT)
                .replace("<id>", String.valueOf(i))
                .replace("<note>", data.getNotes().get(i - 1))));

        sender.sendMessage("");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Userdata data = this.profiles.getUserdata(event.getPlayer());
        if(data.getNotes().isEmpty()) return;

        this.broadcasts.sendStaffMessage("");

        this.broadcasts.sendStaffMessage(this.messages.prefix() + this.messages.message(
            NotesMessage.NOTES_COMMAND_MESSAGE).replace("<player>", event.getPlayer().getName()));

        IntStream.rangeClosed(1, data.getNotes().size()).forEach(i ->
            this.broadcasts.sendStaffMessage(this.messages.message(NotesMessage.NOTES_COMMAND_FORMAT)
                .replace("<id>", String.valueOf(i))
                .replace("<note>", data.getNotes().get(i - 1))));

        this.broadcasts.sendStaffMessage("");
    }
}
