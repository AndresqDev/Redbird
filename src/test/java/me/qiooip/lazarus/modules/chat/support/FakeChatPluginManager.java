package me.qiooip.lazarus.modules.chat.support;

import org.bukkit.plugin.PluginManager;

import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FakeChatPluginManager {

    public static PluginManager create(Collection<String> enabled, List<String> queries) {
        Set<String> enabledSet = new HashSet<>(enabled);

        return (PluginManager) Proxy.newProxyInstance(
            FakeChatPluginManager.class.getClassLoader(),
            new Class<?>[] {PluginManager.class},
            (proxy, method, args) -> {
                if(method.getName().equals("isPluginEnabled") && args != null && args.length == 1) {
                    String name = (String) args[0];
                    queries.add(name);
                    return enabledSet.contains(name);
                }
                if(method.getName().equals("equals")) {
                    return proxy == args[0];
                }
                if(method.getName().equals("hashCode")) {
                    return System.identityHashCode(proxy);
                }
                if(method.getName().equals("toString")) {
                    return "FakeChatPluginManager";
                }
                throw new UnsupportedOperationException(method.getName());
            });
    }
}
