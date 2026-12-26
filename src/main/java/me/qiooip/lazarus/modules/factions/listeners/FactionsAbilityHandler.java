package me.qiooip.lazarus.modules.factions.listeners;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsAbilityActivation;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersClaims;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersMessages;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersSettings;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersTimers;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class FactionsAbilityHandler {

    private final FactionsListenersClaims claims;
    private final FactionsListenersSettings settings;
    private final FactionsListenersMessages messages;
    private final FactionsListenersTimers timers;

    public FactionsAbilityHandler(
        FactionsListenersClaims claims,
        FactionsListenersSettings settings,
        FactionsListenersMessages messages,
        FactionsListenersTimers timers
    ) {
        this.claims = Objects.requireNonNull(claims, "claims");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.timers = Objects.requireNonNull(timers, "timers");
    }

    public void onAbilityActivated(FactionsAbilityActivation activation) {
        if(activation.isProjectileAbility()) return;

        Player player = activation.getPlayer();

        if(this.shouldDenyAbilityUsage(player, activation.getLocation())) {
            activation.cancel();
            return;
        }

        Faction factionAt = this.claims.getFactionAt(player.getLocation());

        if(factionAt instanceof SystemFaction && !((SystemFaction) factionAt).isAbilities()) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.factionsAbilitiesUsageDenied()
                .replace("<faction>", factionAt.getDisplayName(player)));

            activation.cancel();
        }
    }

    public void onProjectileAbilityActivated(FactionsAbilityActivation activation) {
        Player player = activation.getPlayer();

        if(this.shouldDenyAbilityUsage(player, activation.getLocation())) {
            activation.cancel();
            return;
        }

        Faction factionAt = this.claims.getFactionAt(activation.getLocation());

        if(factionAt instanceof SystemFaction && !((SystemFaction) factionAt).isAbilities()) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.factionsAbilitiesUsageDenied()
                .replace("<faction>", factionAt.getDisplayName(player)));

            this.timers.cancelEnderPearlTimer(player);
            activation.refundAbilityItem();

            activation.cancel();
        }
    }

    private boolean shouldDenyAbilityUsage(Player player, Location location) {
        Environment environment = location.getWorld().getEnvironment();

        if(this.settings.abilitiesDenyUsageWorld(environment)) {
            player.sendMessage(this.messages.abilitiesPrefix() + this.messages.abilitiesDenyUsageWorld());
            return true;
        }

        if(this.settings.abilitiesDenyUsageDistanceEnabled(environment)) {
            int denyUsageDistance = this.settings.abilitiesDenyUsageDistanceBlocks(environment);

            if(Math.max(Math.abs(location.getBlockX()), Math.abs(location.getBlockZ())) <= denyUsageDistance) {
                player.sendMessage(this.messages.abilitiesPrefix() + this.messages.abilitiesDenyUsageDistance()
                    .replace("<amount>", String.valueOf(denyUsageDistance)));

                return true;
            }
        }

        return false;
    }
}
