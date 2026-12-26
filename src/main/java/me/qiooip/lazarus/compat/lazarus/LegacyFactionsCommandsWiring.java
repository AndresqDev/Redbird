package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandsModule;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;

public final class LegacyFactionsCommandsWiring {

    private LegacyFactionsCommandsWiring() {
    }

    public static FactionsCommandsModule create(FactionsApi api, CommandRegistrar registrar) {
        LegacyFactionsCommandsIntegrations integrations = new LegacyFactionsCommandsIntegrations();
        return new FactionsCommandsModule(
            api,
            new LegacyFactionsCommandsSettings(),
            new LegacyFactionsCommandsMessages(),
            new LegacyFactionsCommandsFormatting(),
            new LegacyFactionsCommandsServer(),
            new LegacyFactionsCommandsAsync(),
            new LegacyFactionsCommandsClaims(),
            new LegacyFactionsCommandsSelections(),
            new LegacyFactionsCommandsTimers(),
            integrations,
            integrations,
            integrations,
            integrations,
            integrations,
            integrations,
            integrations,
            integrations,
            integrations,
            registrar);
    }
}
