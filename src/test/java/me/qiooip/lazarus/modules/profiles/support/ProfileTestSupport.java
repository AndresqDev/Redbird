package me.qiooip.lazarus.modules.profiles.support;

import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.settings.Settings;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;

public final class ProfileTestSupport {

    private ProfileTestSupport() {
    }

    public static Userdata newUserdata(UUID uuid, String name) {
        Userdata data = new Userdata();
        data.setUuid(uuid);
        data.setName(name);
        data.setKills(0);
        data.setDeaths(0);
        data.setKillstreak(0);
        data.setHighestKillstreak(0);
        data.setBalance(200);
        data.setLives(0);
        data.setSpawnCredits(0);
        data.setReclaimUsed(false);
        data.setSettings(new Settings());
        data.setIgnoring(new ArrayList<>());
        data.setNotes(new ArrayList<>());
        data.setLastKills(new ArrayList<>());
        data.setLastDeaths(new ArrayList<>());
        data.setKitDelays(new HashMap<>());
        return data;
    }

    @SuppressWarnings("unchecked")
    public static Collection<Player> asPlayers(Collection<? extends OfflinePlayer> players) {
        return (Collection<Player>) (Collection<?>) players;
    }

    public static OfflinePlayer offlinePlayer(UUID uuid, String name) {
        return (OfflinePlayer) Proxy.newProxyInstance(
            OfflinePlayer.class.getClassLoader(),
            new Class<?>[] {OfflinePlayer.class},
            (proxy, method, args) -> {
                switch(method.getName()) {
                    case "getUniqueId": return uuid;
                    case "getName": return name;
                    case "toString": return "offline:" + name;
                    case "hashCode": return System.identityHashCode(proxy);
                    case "equals": return proxy == args[0];
                    default: throw new UnsupportedOperationException(method.getName());
                }
            });
    }
}
