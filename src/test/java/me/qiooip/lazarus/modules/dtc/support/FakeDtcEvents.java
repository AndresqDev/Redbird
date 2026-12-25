package me.qiooip.lazarus.modules.dtc.support;

import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.modules.dtc.api.DtcEvents;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class FakeDtcEvents implements DtcEvents {

    public final List<DtcData> startEvents = new ArrayList<>();
    public final List<DtcData> stopEvents = new ArrayList<>();
    public final List<Destroyed> destroyedEvents = new ArrayList<>();
    public Consumer<Player> destroyedListener;
    public int bindCalls;
    public int unbindCalls;

    @Override
    public void fireStart(DtcData data) {
        this.startEvents.add(data);
    }

    @Override
    public void fireStop(DtcData data) {
        this.stopEvents.add(data);
    }

    @Override
    public void fireDestroyed(DtcData data, Player winner) {
        this.destroyedEvents.add(new Destroyed(data, winner));
        if(this.destroyedListener != null) {
            this.destroyedListener.accept(winner);
        }
    }

    @Override
    public void bindDestroyedListener(Consumer<Player> listener) {
        this.bindCalls++;
        this.destroyedListener = listener;
    }

    @Override
    public void unbindDestroyedListener() {
        this.unbindCalls++;
        this.destroyedListener = null;
    }

    public static final class Destroyed {

        public final DtcData data;
        public final Player winner;

        private Destroyed(DtcData data, Player winner) {
            this.data = data;
            this.winner = winner;
        }
    }
}
