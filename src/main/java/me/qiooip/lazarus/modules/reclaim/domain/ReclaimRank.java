package me.qiooip.lazarus.modules.reclaim.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ReclaimRank {

    private final String name;
    private final String permission;
    private final List<String> commands;

    public ReclaimRank(String name, String permission, List<String> commands) {
        this.name = Objects.requireNonNull(name, "name");
        this.permission = Objects.requireNonNull(permission, "permission");
        this.commands = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(commands, "commands")));
    }

    public String name() {
        return this.name;
    }

    public String permission() {
        return this.permission;
    }

    public List<String> commands() {
        return this.commands;
    }
}
