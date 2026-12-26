package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.modules.factions.api.FactionsApi;

import java.lang.reflect.Field;

public final class FactionsFacadeBinder {

    private FactionsFacadeBinder() {
    }

    public static FactionsManager previous() {
        return FactionsManager.getInstance();
    }

    public static FactionsManager attach(FactionsApi api) {
        return new FactionsManager(api);
    }

    public static void restore(FactionsManager previous) {
        try {
            Field field = FactionsManager.class.getDeclaredField("instance");
            field.setAccessible(true);
            field.set(null, previous);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }
}
