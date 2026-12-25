package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.games.Placeholder;
import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.modules.conquest.api.ConquestFormatter;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyConquestFormatter implements ConquestFormatter {

    @Override
    public String formatConquest(ConquestData conquest, String message) {
        return Placeholder.ConquestReplacer.parse(conquest, message);
    }

    @Override
    public boolean isInteger(String value) {
        return StringUtils.isInteger(value);
    }
}
