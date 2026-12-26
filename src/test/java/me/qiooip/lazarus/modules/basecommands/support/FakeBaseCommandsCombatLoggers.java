package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsCombatLoggers;

import java.util.ArrayList;
import java.util.List;

public final class FakeBaseCommandsCombatLoggers implements BaseCommandsCombatLoggers {

    public final List<Boolean> states = new ArrayList<>();

    @Override
    public void setKickAll(boolean kickAll) {
        this.states.add(kickAll);
    }
}
