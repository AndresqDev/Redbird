package me.qiooip.lazarus.modules.notes.api;

public interface NotesFormatter {

    String joinArray(String[] args, String delimiter, int start);

    boolean isInteger(String value);
}
