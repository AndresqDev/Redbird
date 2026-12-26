package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicEvents;
import me.qiooip.lazarus.modules.dynamic.api.DynamicKick;

import java.util.Objects;
import java.util.function.Consumer;

public final class FakeDynamicEvents implements DynamicEvents {

    public Consumer<DynamicKick> listener;
    public int bindCalls;
    public int unbindCalls;

    @Override
    public void bindKickListener(Consumer<DynamicKick> listener) {
        this.bindCalls++;
        this.listener = Objects.requireNonNull(listener, "listener");
    }

    @Override
    public void unbindKickListener() {
        this.unbindCalls++;
        this.listener = null;
    }

    public void fire(DynamicKick kick) {
        if(this.listener != null) {
            this.listener.accept(kick);
        }
    }
}
