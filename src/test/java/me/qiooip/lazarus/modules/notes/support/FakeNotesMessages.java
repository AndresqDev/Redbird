package me.qiooip.lazarus.modules.notes.support;

import me.qiooip.lazarus.modules.notes.api.NotesMessage;
import me.qiooip.lazarus.modules.notes.api.NotesMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeNotesMessages implements NotesMessages {

    public String prefix = "P";
    public final Map<NotesMessage, String> messages = new EnumMap<>(NotesMessage.class);
    public List<String> usageLines = new ArrayList<>(Arrays.asList("USAGE1", "USAGE2"));

    public FakeNotesMessages() {
        this.put(NotesMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(NotesMessage.COMMANDS_PLAYER_NOT_ONLINE, "OFFLINE <player>");
        this.put(NotesMessage.COMMANDS_INVALID_NUMBER, "INVALID_NUMBER");
        this.put(NotesMessage.NOTES_COMMAND_MESSAGE, "NOTES <player>");
        this.put(NotesMessage.NOTES_COMMAND_NO_NOTES, "NO_NOTES <player>");
        this.put(NotesMessage.NOTES_COMMAND_NOTE_ADDED, "ADDED <player>");
        this.put(NotesMessage.NOTES_COMMAND_NOTE_REMOVED, "REMOVED <id>");
        this.put(NotesMessage.NOTES_COMMAND_NOTE_DOESNT_EXIST, "MISSING <id>");
        this.put(NotesMessage.NOTES_COMMAND_FORMAT, "F <id> <note>");
    }

    public FakeNotesMessages put(NotesMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(NotesMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> usageLines() {
        return this.usageLines;
    }
}
