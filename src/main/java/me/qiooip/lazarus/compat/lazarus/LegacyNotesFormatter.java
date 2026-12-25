package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.notes.api.NotesFormatter;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyNotesFormatter implements NotesFormatter {

    @Override
    public String joinArray(String[] args, String delimiter, int start) {
        return StringUtils.joinArray(args, delimiter, start);
    }

    @Override
    public boolean isInteger(String value) {
        return StringUtils.isInteger(value);
    }
}
