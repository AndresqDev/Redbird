package me.qiooip.lazarus.modules.killstreak.support;

import me.qiooip.lazarus.modules.killstreak.api.KillstreakCommands;

import java.util.ArrayList;
import java.util.List;

public final class FakeKillstreakCommands implements KillstreakCommands {

    public final List<String> dispatched = new ArrayList<>();

    @Override
    public void dispatchConsole(String command) {
        this.dispatched.add(command);
    }
}
