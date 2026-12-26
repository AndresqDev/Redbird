package me.qiooip.lazarus.tab.module;

import me.qiooip.lazarus.tab.PlayerTab;

public abstract class ParametrizedTabModule<T> extends TabModule {

    public ParametrizedTabModule(String configSection) {
        super(configSection);
    }

    protected ParametrizedTabModule(boolean enabled, int startSlot) {
        super(enabled, startSlot);
    }

    public abstract void apply(PlayerTab tab, T parameter);
}
