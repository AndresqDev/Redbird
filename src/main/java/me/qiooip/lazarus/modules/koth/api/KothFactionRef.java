package me.qiooip.lazarus.modules.koth.api;

import java.util.UUID;

public final class KothFactionRef {

    private final UUID id;
    private final String color;

    public KothFactionRef(UUID id, String color) {
        this.id = id;
        this.color = color;
    }

    public UUID getId() {
        return this.id;
    }

    public String getColor() {
        return this.color;
    }
}
