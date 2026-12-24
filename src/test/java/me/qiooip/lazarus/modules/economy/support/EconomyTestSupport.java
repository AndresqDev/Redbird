package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.command.CommandSender;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class EconomyTestSupport {

    private EconomyTestSupport() {
    }

    public static Userdata userdata(UUID uuid, String name, int balance) {
        Userdata data = new Userdata();
        data.setUuid(uuid);
        data.setName(name);
        data.setBalance(balance);
        return data;
    }

    public static Userdata userdata(FakePlayer player, int balance) {
        return userdata(player.getUniqueId(), player.getName(), balance);
    }

    public static CommandSender sender(String name, String... permissions) {
        Set<String> allowed = new HashSet<>(Arrays.asList(permissions));
        return (CommandSender) Proxy.newProxyInstance(
            CommandSender.class.getClassLoader(),
            new Class<?>[] {CommandSender.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "getName": return name;
                    case "sendMessage": return null;
                    case "hasPermission": return allowed.contains(args[0]);
                    case "isPermissionSet": return allowed.contains(args[0]);
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    case "toString": return "sender:" + name;
                    default: return defaultValue(method.getReturnType());
                }
            });
    }

    public static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == double.class) return 0.0D;
        if (type == float.class) return 0.0F;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        if (type == char.class) return '\0';
        return null;
    }
}
