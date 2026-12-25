package me.qiooip.lazarus.modules.eotw.support;

import me.qiooip.lazarus.modules.eotw.api.EotwEvents;

import java.util.function.Consumer;

public final class FakeEotwEvents implements EotwEvents {

    public Consumer<String> callback;
    public int bindCalls;
    public int unbindCalls;
    public boolean bound;

    @Override
    public void bind(Consumer<String> onPlayerFactionCreate) {
        this.callback = onPlayerFactionCreate;
        this.bindCalls++;
        this.bound = true;
    }

    @Override
    public void unbind() {
        this.callback = null;
        this.unbindCalls++;
        this.bound = false;
    }

    public void firePlayerFactionCreate(String factionName) {
        if(this.callback != null) {
            this.callback.accept(factionName);
        }
    }
}
