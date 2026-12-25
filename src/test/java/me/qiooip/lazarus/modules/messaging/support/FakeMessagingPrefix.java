package me.qiooip.lazarus.modules.messaging.support;

import me.qiooip.lazarus.modules.messaging.api.MessagingPrefix;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeMessagingPrefix implements MessagingPrefix {

    public final Map<String, String> prefixes = new HashMap<>();
    public final List<String> calls = new ArrayList<>();

    @Override
    public String prefix(Player player) {
        String name = player.getName();
        this.calls.add(name);
        return this.prefixes.getOrDefault(name, "R:" + name);
    }
}
