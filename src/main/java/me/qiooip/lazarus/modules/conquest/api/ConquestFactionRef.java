package me.qiooip.lazarus.modules.conquest.api;

import java.util.UUID;

public final class ConquestFactionRef {

    private final UUID id;
    private final String name;

    public ConquestFactionRef(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }
}
