package me.qiooip.lazarus.modules.notes.support;

import me.qiooip.lazarus.modules.notes.api.NotesBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeNotesBroadcasts implements NotesBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendStaffMessage(String message) {
        this.messages.add(message);
    }
}
