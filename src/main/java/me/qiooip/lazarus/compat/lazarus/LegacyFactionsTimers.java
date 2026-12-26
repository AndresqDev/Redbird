package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.api.FactionsTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class LegacyFactionsTimers implements FactionsTimers {

    @Override
    public boolean isCreateCooldownActive(Player player) {
        return TimerManager.getInstance().getCooldownTimer().isActive(player, "FACTION_CREATE");
    }

    @Override
    public long createCooldownRemaining(Player player) {
        return TimerManager.getInstance().getCooldownTimer().getCooldown(player, "FACTION_CREATE");
    }

    @Override
    public void activateCreateCooldown(Player player) {
        TimerManager.getInstance().getCooldownTimer()
            .activate(player, "FACTION_CREATE", Config.FACTION_CREATE_COOLDOWN, null);
    }

    @Override
    public String formatDurationWords(long millis) {
        return StringUtils.formatDurationWords(millis);
    }

    @Override
    public void addDtrRegen(PlayerFaction faction, double dtr) {
        TimerManager.getInstance().getDtrRegenTimer().addFaction(faction, dtr);
    }

    @Override
    public void removeDtrRegen(PlayerFaction faction) {
        TimerManager.getInstance().getDtrRegenTimer().removeFaction(faction);
    }

    @Override
    public void cancelFactionFreeze(UUID factionId) {
        TimerManager.getInstance().getFactionFreezeTimer().cancel(factionId);
    }

    @Override
    public void activateRally(PlayerFaction faction) {
        TimerManager.getInstance().getFactionRallyTimer().activate(faction);
    }

    @Override
    public void cancelRally(UUID factionId) {
        TimerManager.getInstance().getFactionRallyTimer().cancel(factionId);
    }

    @Override
    public boolean isHomeTeleportActive(UUID uuid) {
        return TimerManager.getInstance().getHomeTimer().isActive(uuid);
    }

    @Override
    public void cancelHomeTeleport(UUID uuid) {
        TimerManager.getInstance().getHomeTimer().cancel(uuid);
    }
}
