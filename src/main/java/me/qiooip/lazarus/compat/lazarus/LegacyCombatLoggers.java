package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.handlers.logger.CombatLogger;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerHandle;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggers;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public final class LegacyCombatLoggers implements CombatLoggers {

    @Override
    public void registerType() {
        NmsUtils.getInstance().registerCombatLogger(Config.COMBAT_LOGGER_TYPE);
    }

    @Override
    public CombatLoggerHandle spawn(World world, Player player) {
        CombatLogger combatLogger = NmsUtils.getInstance()
            .spawnCombatLogger(world, player, Config.COMBAT_LOGGER_TYPE);

        return combatLogger == null ? null : new LegacyHandle(combatLogger);
    }

    private static final class LegacyHandle implements CombatLoggerHandle {

        private final CombatLogger logger;

        private LegacyHandle(CombatLogger logger) {
            this.logger = logger;
        }

        @Override
        public void removeCombatLogger() {
            this.logger.removeCombatLogger();
        }

        @Override
        public float getCombatLoggerHealth() {
            return this.logger.getCombatLoggerHealth();
        }

        @Override
        public Location getCombatLoggerLocation() {
            return this.logger.getCombatLoggerLocation();
        }

        @Override
        public void handleEffectChanges(Player player) {
            this.logger.handleEffectChanges(player);
        }
    }
}
