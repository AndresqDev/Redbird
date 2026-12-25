package me.qiooip.lazarus.modules.freeze.support;

import me.qiooip.lazarus.modules.freeze.api.FreezeEvents;
import me.qiooip.lazarus.modules.freeze.api.FreezeScope;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeFreezeEvents implements FreezeEvents {

    public boolean cancelFreeze;
    public boolean cancelUnfreeze;
    public final List<Call> freezeCalls = new ArrayList<>();
    public final List<Call> unfreezeCalls = new ArrayList<>();

    @Override
    public boolean fireFreeze(CommandSender sender, Player target, FreezeScope scope) {
        this.freezeCalls.add(new Call(sender, target, scope));
        return this.cancelFreeze;
    }

    @Override
    public boolean fireUnfreeze(CommandSender sender, Player target, FreezeScope scope) {
        this.unfreezeCalls.add(new Call(sender, target, scope));
        return this.cancelUnfreeze;
    }

    public static final class Call {

        public final CommandSender sender;
        public final Player target;
        public final FreezeScope scope;

        private Call(CommandSender sender, Player target, FreezeScope scope) {
            this.sender = sender;
            this.target = target;
            this.scope = scope;
        }
    }
}
