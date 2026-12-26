package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.factions.api.ClaimsScheduler;
import me.qiooip.lazarus.modules.factions.api.ClaimsStorage;
import me.qiooip.lazarus.modules.factions.claims.ClaimsModule;
import me.qiooip.lazarus.modules.factions.storage.JsonClaimsStorage;
import me.qiooip.lazarus.modules.factions.storage.MongoClaimsStorage;
import me.qiooip.lazarus.platform.bukkit.events.BukkitListenerRegistrar;
import org.bukkit.plugin.Plugin;

public final class LegacyClaimsWiring {

    private LegacyClaimsWiring() {
    }

    public static ClaimsModule createJsonModule(Plugin plugin) {
        ClaimsScheduler scheduler = new LegacyClaimsScheduler();
        ClaimsStorage storage = new JsonClaimsStorage(new LegacyClaimsJsonFiles(), new LegacyClaimsJsonCodec());
        return createModule(storage, scheduler, plugin);
    }

    public static ClaimsModule createMongoModule(Plugin plugin) {
        LegacyClaimsJsonFiles files = Config.FACTIONS_DIR != null ? new LegacyClaimsJsonFiles() : null;
        ClaimsScheduler scheduler = new LegacyClaimsScheduler();
        ClaimsStorage storage = new MongoClaimsStorage(new LegacyClaimsMongoCollections(), scheduler,
            files == null ? null : files.claimsFile());
        return createModule(storage, scheduler, plugin);
    }

    private static ClaimsModule createModule(ClaimsStorage storage, ClaimsScheduler scheduler, Plugin plugin) {
        return new ClaimsModule(
            storage,
            new LegacyClaimsSettings(),
            new LegacyClaimsMessages(),
            new LegacyClaimsFactions(),
            new LegacyClaimsSelection(),
            new LegacyClaimsGlass(),
            new LegacyClaimsEconomy(),
            new LegacyClaimsServer(),
            new LegacyClaimsFormat(),
            scheduler,
            new LegacyFactionsLog(),
            new BukkitListenerRegistrar(plugin));
    }
}
