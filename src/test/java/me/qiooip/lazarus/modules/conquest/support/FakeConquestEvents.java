package me.qiooip.lazarus.modules.conquest.support;

import me.qiooip.lazarus.modules.conquest.api.ConquestEvents;

public final class FakeConquestEvents implements ConquestEvents {

    public int bindCalls;
    public int unbindCalls;
    public boolean bound;

    @Override
    public void bind() {
        this.bindCalls++;
        this.bound = true;
    }

    @Override
    public void unbind() {
        this.unbindCalls++;
        this.bound = false;
    }
}
