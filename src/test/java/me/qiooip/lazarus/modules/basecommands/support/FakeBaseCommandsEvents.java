package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsEvents;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeBaseCommandsEvents implements BaseCommandsEvents {

    public boolean cancelled;
    public final Map<Player, Boolean> cancelledPlayers = new HashMap<>();
    public final List<KickCall> calls = new ArrayList<>();

    @Override
    public boolean callKick(Player player, String reason) {
        this.calls.add(new KickCall(player, reason));
        Boolean value = this.cancelledPlayers.get(player);
        return value != null ? value : this.cancelled;
    }

    public static final class KickCall {

        public final Player player;
        public final String reason;

        private KickCall(Player player, String reason) {
            this.player = player;
            this.reason = reason;
        }
    }
}
