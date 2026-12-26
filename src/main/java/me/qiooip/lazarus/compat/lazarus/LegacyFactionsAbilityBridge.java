package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.abilities.event.AbilityActivatedEvent;
import me.qiooip.lazarus.abilities.event.ProjectileAbilityActivatedEvent;
import me.qiooip.lazarus.modules.factions.listeners.FactionsAbilityHandler;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsAbilityActivation;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public final class LegacyFactionsAbilityBridge implements Listener {

    private final FactionsAbilityHandler handler;

    public LegacyFactionsAbilityBridge(FactionsAbilityHandler handler) {
        this.handler = handler;
    }

    @EventHandler
    public void onAbilityActivated(AbilityActivatedEvent event) {
        this.handler.onAbilityActivated(new Activation(event.getPlayer(), event.getLocation(),
            event.isProjectileAbility(), () -> event.setCancelled(true), () -> { }));
    }

    @EventHandler
    public void onProjectileAbilityActivated(ProjectileAbilityActivatedEvent event) {
        Player player = event.getPlayer();
        this.handler.onProjectileAbilityActivated(new Activation(player, event.getLocation(), false,
            () -> event.setCancelled(true), () -> event.getAbilityItem().handleAbilityRefund(player, null)));
    }

    private static final class Activation implements FactionsAbilityActivation {

        private final Player player;
        private final Location location;
        private final boolean projectileAbility;
        private final Runnable cancel;
        private final Runnable refund;

        private Activation(Player player, Location location, boolean projectileAbility,
                          Runnable cancel, Runnable refund) {
            this.player = player;
            this.location = location;
            this.projectileAbility = projectileAbility;
            this.cancel = cancel;
            this.refund = refund;
        }

        @Override
        public Player getPlayer() {
            return this.player;
        }

        @Override
        public Location getLocation() {
            return this.location;
        }

        @Override
        public boolean isProjectileAbility() {
            return this.projectileAbility;
        }

        @Override
        public void cancel() {
            this.cancel.run();
        }

        @Override
        public void refundAbilityItem() {
            this.refund.run();
        }
    }
}
