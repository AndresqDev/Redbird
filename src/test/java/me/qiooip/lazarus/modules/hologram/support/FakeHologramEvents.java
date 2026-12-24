package me.qiooip.lazarus.modules.hologram.support;

import me.qiooip.lazarus.modules.hologram.api.HologramEvents;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class FakeHologramEvents implements HologramEvents {

    private Consumer<LeaderboardKind> listener;
    public int bindCalls;
    public int unbindCalls;
    public final List<LeaderboardKind> fired = new ArrayList<>();

    @Override
    public void bind(Consumer<LeaderboardKind> listener) {
        this.listener = listener;
        this.bindCalls++;
    }

    @Override
    public void unbind() {
        this.listener = null;
        this.unbindCalls++;
    }

    public boolean isBound() {
        return this.listener != null;
    }

    public void fire(LeaderboardKind kind) {
        this.fired.add(kind);
        if(this.listener != null) {
            this.listener.accept(kind);
        }
    }
}
