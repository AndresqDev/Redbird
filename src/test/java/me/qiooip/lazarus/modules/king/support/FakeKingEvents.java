package me.qiooip.lazarus.modules.king.support;

import me.qiooip.lazarus.modules.king.api.KingEvents;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public final class FakeKingEvents implements KingEvents {

    public final List<Killed> killedEvents = new ArrayList<>();
    public BiConsumer<Player, Player> killedListener;
    public int bindCalls;
    public int unbindCalls;
    public RuntimeException bindFailure;

    @Override
    public void fireKingKilled(Player king, Player killer) {
        this.killedEvents.add(new Killed(king, killer));
        if(this.killedListener != null) {
            this.killedListener.accept(king, killer);
        }
    }

    @Override
    public void bindKilledListener(BiConsumer<Player, Player> listener) {
        this.bindCalls++;
        if(this.bindFailure != null) {
            throw this.bindFailure;
        }
        this.killedListener = listener;
    }

    @Override
    public void unbindKilledListener() {
        this.unbindCalls++;
        this.killedListener = null;
    }

    public static final class Killed {

        public final Player king;
        public final Player killer;

        private Killed(Player king, Player killer) {
            this.king = king;
            this.killer = killer;
        }
    }
}
