package me.qiooip.lazarus.modules.notes.support;

import me.qiooip.lazarus.modules.notes.api.NotesFormatter;
import me.qiooip.lazarus.utils.StringUtils;

public final class FakeNotesFormatter implements NotesFormatter {

    public String lastDelimiter;
    public int lastStart = -1;

    @Override
    public String joinArray(String[] args, String delimiter, int start) {
        this.lastDelimiter = delimiter;
        this.lastStart = start;
        return StringUtils.joinArray(args, delimiter, start);
    }

    @Override
    public boolean isInteger(String value) {
        return StringUtils.isInteger(value);
    }
}
