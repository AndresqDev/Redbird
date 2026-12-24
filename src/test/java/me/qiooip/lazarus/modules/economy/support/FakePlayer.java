package me.qiooip.lazarus.modules.economy.support;

import org.bukkit.entity.Player;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class FakePlayer {

    private final UUID uuid;
    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private Player player;
    private boolean online = true;
    private boolean playedBefore = true;

    public FakePlayer(String name) {
        this(UUID.randomUUID(), name);
    }

    public FakePlayer(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
        this.player = (Player) Proxy.newProxyInstance(
            Player.class.getClassLoader(),
            new Class<?>[] {Player.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "getUniqueId": return this.uuid;
                    case "getName": return this.name;
                    case "isOnline": return this.online;
                    case "hasPlayedBefore": return this.playedBefore;
                    case "getPlayer": return this.online ? this.player : null;
                    case "sendMessage":
                        if (args[0] instanceof String) {
                            this.messages.add((String) args[0]);
                        } else {
                            this.messages.addAll(Arrays.asList((String[]) args[0]));
                        }
                        return null;
                    case "hasPermission":
                    case "isPermissionSet":
                        return this.permissions.contains(args[0]);
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    case "toString": return "FakePlayer:" + this.name;
                    default: return EconomyTestSupport.defaultValue(method.getReturnType());
                }
            });
    }

    public UUID getUniqueId() {
        return this.uuid;
    }

    public String getName() {
        return this.name;
    }

    public Player asPlayer() {
        return this.player;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public FakePlayer online(boolean online) {
        this.online = online;
        return this;
    }

    public FakePlayer playedBefore(boolean playedBefore) {
        this.playedBefore = playedBefore;
        return this;
    }

    public FakePlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }
}
