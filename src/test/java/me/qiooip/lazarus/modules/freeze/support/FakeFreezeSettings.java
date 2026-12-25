package me.qiooip.lazarus.modules.freeze.support;

import me.qiooip.lazarus.modules.freeze.api.FreezeSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeFreezeSettings implements FreezeSettings {

    public int messageInterval = 10;
    public List<String> disabledCommands = new ArrayList<>(Arrays.asList("/f home", "/logout"));

    @Override
    public int messageInterval() {
        return this.messageInterval;
    }

    @Override
    public List<String> disabledCommands() {
        return this.disabledCommands;
    }
}
