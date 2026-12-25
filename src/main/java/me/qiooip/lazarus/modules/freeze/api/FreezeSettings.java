package me.qiooip.lazarus.modules.freeze.api;

import java.util.List;

public interface FreezeSettings {

    int messageInterval();

    List<String> disabledCommands();
}
