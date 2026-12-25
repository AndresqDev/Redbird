package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.notes.api.NotesMessage;
import me.qiooip.lazarus.modules.notes.api.NotesMessages;

import java.util.List;

public final class LegacyNotesMessages implements NotesMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(NotesMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            case NOTES_COMMAND_MESSAGE: return Language.NOTES_COMMAND_MESSAGE;
            case NOTES_COMMAND_NO_NOTES: return Language.NOTES_COMMAND_NO_NOTES;
            case NOTES_COMMAND_NOTE_ADDED: return Language.NOTES_COMMAND_NOTE_ADDED;
            case NOTES_COMMAND_NOTE_REMOVED: return Language.NOTES_COMMAND_NOTE_REMOVED;
            case NOTES_COMMAND_NOTE_DOESNT_EXIST: return Language.NOTES_COMMAND_NOTE_DOESNT_EXIST;
            case NOTES_COMMAND_FORMAT: return Language.NOTES_COMMAND_FORMAT;
            default: throw new IllegalArgumentException("Unknown notes message: " + message);
        }
    }

    @Override
    public List<String> usageLines() {
        return Language.NOTES_COMMAND_USAGE;
    }
}
