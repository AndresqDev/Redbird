package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvp.api.PvpMessages;

import java.util.List;

public final class LegacyPvpMessages implements PvpMessages {

    @Override
    public String text(String path) {
        return Lazarus.getInstance().getLanguage().getString(path);
    }

    @Override
    public List<String> lines(String path) {
        return Lazarus.getInstance().getLanguage().getStringList(path);
    }
}
