package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeBaseCommandsSettings implements BaseCommandsSettings {

    public boolean combatTagDisableEnderchests;
    public int renameMaxLength = 16;
    public List<String> renameBlacklistedWords = new ArrayList<>(Arrays.asList("bad", "word"));
    public boolean kitmapModeEnabled;
    public boolean kitmapKillstreakEnabled;

    @Override
    public boolean combatTagDisableEnderchests() {
        return this.combatTagDisableEnderchests;
    }

    @Override
    public int renameMaxLength() {
        return this.renameMaxLength;
    }

    @Override
    public List<String> renameBlacklistedWords() {
        return this.renameBlacklistedWords;
    }

    @Override
    public boolean kitmapModeEnabled() {
        return this.kitmapModeEnabled;
    }

    @Override
    public boolean kitmapKillstreakEnabled() {
        return this.kitmapKillstreakEnabled;
    }
}
