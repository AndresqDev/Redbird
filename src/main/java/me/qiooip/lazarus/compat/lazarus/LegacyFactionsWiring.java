package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.FactionsModule;
import me.qiooip.lazarus.modules.factions.api.FactionsScheduler;
import me.qiooip.lazarus.modules.factions.api.FactionsStorage;
import me.qiooip.lazarus.modules.factions.storage.JsonFactionsStorage;
import me.qiooip.lazarus.modules.factions.storage.MongoFactionsStorage;
import me.qiooip.lazarus.platform.bukkit.events.BukkitListenerRegistrar;
import org.bukkit.plugin.Plugin;

public final class LegacyFactionsWiring {

    private LegacyFactionsWiring() {
    }

    public static FactionsModule createJsonModule(Plugin plugin) {
        FactionsStorage storage = new JsonFactionsStorage(new LegacyFactionsJsonFiles(), new LegacyFactionsJsonCodec());
        return createModule(storage, new LegacyFactionsScheduler(), plugin);
    }

    public static FactionsModule createMongoModule(Plugin plugin) {
        FactionsScheduler scheduler = new LegacyFactionsScheduler();
        FactionsStorage storage = new MongoFactionsStorage(new LegacyFactionsMongoCollections(),
            new LegacyFactionsLocations(), scheduler);
        return createModule(storage, scheduler, plugin);
    }

    private static FactionsModule createModule(FactionsStorage storage, FactionsScheduler scheduler, Plugin plugin) {
        return new FactionsModule(
            storage,
            new LegacyFactionsSettings(),
            new LegacyFactionsMessages(),
            scheduler,
            new LegacyFactionsServer(),
            new LegacyFactionsTimers(),
            new LegacyFactionsClaims(),
            new LegacyFactionsScoreboards(),
            new LegacyFactionsLog(),
            new BukkitListenerRegistrar(plugin),
            new LegacyFactionsListenersModule(plugin));
    }
}
