package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChange;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtEvents;

import java.util.Objects;
import java.util.function.Consumer;

public final class FakePvpProtEvents implements PvpProtEvents {

    public Consumer<PvpProtClaimChange> listener;
    public int bindCalls;
    public int unbindCalls;

    @Override
    public void bind(Consumer<PvpProtClaimChange> onChange) {
        this.bindCalls++;
        this.listener = Objects.requireNonNull(onChange, "onChange");
    }

    @Override
    public void unbind() {
        this.unbindCalls++;
        this.listener = null;
    }

    public void fire(PvpProtClaimChange change) {
        if(this.listener != null) {
            this.listener.accept(change);
        }
    }
}
