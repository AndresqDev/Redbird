package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.notes.api.NotesBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyNotesBroadcasts implements NotesBroadcasts {

    @Override
    public void sendStaffMessage(String message) {
        Messages.sendMessage(message, "lazarus.staff");
    }
}
