package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.handlers.event.freeze.FreezePlayerEvent;
import me.qiooip.lazarus.handlers.event.freeze.FreezeType;
import me.qiooip.lazarus.handlers.event.freeze.UnfreezePlayerEvent;
import me.qiooip.lazarus.modules.freeze.api.FreezeEvents;
import me.qiooip.lazarus.modules.freeze.api.FreezeScope;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class LegacyFreezeEvents implements FreezeEvents {

    @Override
    public boolean fireFreeze(CommandSender sender, Player target, FreezeScope scope) {
        return new FreezePlayerEvent(sender, target, this.type(scope)).isCancelled();
    }

    @Override
    public boolean fireUnfreeze(CommandSender sender, Player target, FreezeScope scope) {
        return new UnfreezePlayerEvent(sender, target, this.type(scope)).isCancelled();
    }

    private FreezeType type(FreezeScope scope) {
        return scope == FreezeScope.SERVER ? FreezeType.SERVER : FreezeType.PLAYER;
    }
}
