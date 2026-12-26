package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.modules.factions.api.FactionsLog;

import java.util.ArrayList;
import java.util.List;

public final class FakeFactionsLog implements FactionsLog {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void log(String message) {
        this.messages.add(message);
    }
}
