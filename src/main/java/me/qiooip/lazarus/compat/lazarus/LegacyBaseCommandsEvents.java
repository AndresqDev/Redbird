package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.handlers.event.LazarusKickEvent;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent.KickType;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsEvents;
import org.bukkit.entity.Player;

import java.util.function.BiFunction;

public final class LegacyBaseCommandsEvents implements BaseCommandsEvents {

    private final BiFunction<Player, String, Boolean> kickCaller;

    public LegacyBaseCommandsEvents() {
        this((player, reason) -> new LazarusKickEvent(player, KickType.KICKALL, reason)
            .isCancelled());
    }

    public LegacyBaseCommandsEvents(BiFunction<Player, String, Boolean> kickCaller) {
        this.kickCaller = kickCaller;
    }

    @Override
    public boolean callKick(Player player, String reason) {
        return this.kickCaller.apply(player, reason);
    }
}
