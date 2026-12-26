package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicServer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FakeDynamicServer implements DynamicServer {

    public final Set<String> online = new HashSet<>();
    public final List<String> calls = new ArrayList<>();

    @Override
    public boolean isOnline(String name) {
        this.calls.add(name);
        return this.online.contains(name);
    }
}
