package me.qiooip.lazarus.modules.lunarclient.api;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class LunarModSettings {

    private final Map<String, LunarModOption> options;

    public LunarModSettings(Collection<String> disabledMods) {
        Map<String, LunarModOption> result = new LinkedHashMap<>();

        for(String id : disabledMods) {
            result.put(id, new LunarModOption(false, new HashMap<>()));
        }

        this.options = Collections.unmodifiableMap(result);
    }

    public Map<String, LunarModOption> getOptions() {
        return this.options;
    }
}
