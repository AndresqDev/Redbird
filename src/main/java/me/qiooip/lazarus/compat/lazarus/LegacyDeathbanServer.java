package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.deathban.event.PlayerDeathbanEvent;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent.KickType;
import me.qiooip.lazarus.modules.deathban.api.DeathbanServer;
import me.qiooip.lazarus.utils.Messages;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class LegacyDeathbanServer implements DeathbanServer {

    private final Plugin plugin;

    public LegacyDeathbanServer(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean isDeathbanFaction(Player player) {
        return ClaimManager.getInstance().getFactionAt(player).isDeathban();
    }

    @Override
    public void saveInventoryUponDeath(Player player) {
        Lazarus.getInstance().getInventoryRestoreManager().saveInventoryUponDeath(player);
    }

    @Override
    public boolean fireDeathbanEvent(Player player) {
        return new PlayerDeathbanEvent(player).isCancelled();
    }

    @Override
    public void kick(Player player, String message) {
        LazarusKickEvent event = new LazarusKickEvent(player, KickType.DEATHBAN, message);

        if(!event.isCancelled()) {
            player.kickPlayer(message);
        }
    }

    @Override
    public boolean isEotwActive() {
        return Lazarus.getInstance().getEotwHandler().isActive();
    }

    @Override
    public void broadcastStaff(String message) {
        Messages.sendMessage(message, "lazarus.staff");
    }

    @Override
    public String formatLocation(Location location) {
        return StringUtils.getLocationNameWithWorld(location);
    }

    @Override
    public OfflinePlayer findOfflinePlayer(String name) {
        return Bukkit.getOfflinePlayer(name);
    }

    @Override
    public void runSyncLater(Runnable runnable, long delayTicks) {
        Bukkit.getScheduler().runTaskLater(this.plugin, runnable, delayTicks);
    }

    @Override
    public void runAsync(Runnable runnable) {
        Bukkit.getScheduler().runTaskAsynchronously(this.plugin, runnable);
    }

    @Override
    public void logLoaded(int count) {
        Lazarus.getInstance().log("- &7Loaded &a" + count + " &7deathbans.");
    }

    @Override
    public void logSaved(int count) {
        Lazarus.getInstance().log("- &7Saved &a" + count + " &7deathbans.");
    }

    @Override
    public void logDeleted(int count) {
        Lazarus.getInstance().log("- &cDeleted &e" + count + " &cdeathbans.");
    }
}
