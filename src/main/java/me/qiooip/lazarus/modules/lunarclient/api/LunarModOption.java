package me.qiooip.lazarus.modules.lunarclient.api;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class LunarModOption {

    private final boolean enabled;
    private final Map<String, Object> properties;

    public LunarModOption(boolean enabled, Map<String, Object> properties) {
        this.enabled = enabled;
        this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public Map<String, Object> getProperties() {
        return this.properties;
    }
}
