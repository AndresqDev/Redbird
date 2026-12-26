package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsTimers;
import org.bukkit.entity.Player;

public final class FakeBaseCommandsTimers implements BaseCommandsTimers {

    public boolean combatTagged;
    public int calls;

    @Override
    public boolean isCombatTagged(Player player) {
        this.calls++;
        return this.combatTagged;
    }
}
