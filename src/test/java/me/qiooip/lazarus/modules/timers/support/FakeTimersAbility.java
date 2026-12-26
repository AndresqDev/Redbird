package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersAbility;

public final class FakeTimersAbility implements TimersAbility {

    private final String id;
    private final String displayName;

    public FakeTimersAbility(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public String displayName() {
        return this.displayName;
    }

    @Override
    public boolean equals(Object object) {
        if(!(object instanceof FakeTimersAbility)) return false;
        return this.id.equals(((FakeTimersAbility) object).id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
