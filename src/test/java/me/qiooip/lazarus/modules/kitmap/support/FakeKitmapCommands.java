package me.qiooip.lazarus.modules.kitmap.support;

import me.qiooip.lazarus.modules.kitmap.api.KitmapCommands;

import java.util.ArrayList;
import java.util.List;

public final class FakeKitmapCommands implements KitmapCommands {

    public final List<String> dispatched = new ArrayList<>();

    @Override
    public void dispatchConsole(String command) {
        this.dispatched.add(command);
    }
}
