package me.qiooip.lazarus.modules.notes.api;

import java.util.List;

public interface NotesMessages {

    String prefix();

    String message(NotesMessage message);

    List<String> usageLines();
}
