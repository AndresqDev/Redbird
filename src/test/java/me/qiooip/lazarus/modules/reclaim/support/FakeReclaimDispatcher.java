package me.qiooip.lazarus.modules.reclaim.support;

import me.qiooip.lazarus.modules.reclaim.api.ReclaimDispatcher;

import java.util.ArrayList;
import java.util.List;

public final class FakeReclaimDispatcher implements ReclaimDispatcher {

    public final List<String> commands = new ArrayList<>();

    @Override
    public void dispatchConsoleCommand(String command) {
        this.commands.add(command);
    }
}
