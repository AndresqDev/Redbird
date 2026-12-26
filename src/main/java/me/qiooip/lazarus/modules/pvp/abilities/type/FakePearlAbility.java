package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.GameMode;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class FakePearlAbility extends AbilityItem implements Listener {

    private final String metadataName;
    private boolean activateEnderpearlTimer;

    public FakePearlAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.FAKE_PEARL, "FAKE_PEARL", ports, potions);
        this.metadataName = "fakePearl";
        this.removeOneItem = false;
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.activateEnderpearlTimer = abilitySection.getBoolean("ACTIVATE_ENDERPEARL_TIMER");
    }

    public boolean isActivateEnderpearlTimer() {
        return this.activateEnderpearlTimer;
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        if(player.getGameMode() == GameMode.CREATIVE) return false;
        if(this.ports.timers().isEnderPearlActive(player)) return false;

        if(this.ports.settings().enderPearlCooldownEnabled() && this.activateEnderpearlTimer) {
            this.ports.timers().cancelEnderPearl(player);
            this.ports.scheduler().sync(() -> this.ports.timers().activateEnderPearl(player));
        }

        this.ports.metadata().setTrue(player, this.metadataName);
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if(!(event.getEntity().getShooter() instanceof Player)) return;

        Projectile projectile = event.getEntity();
        Player player = (Player) projectile.getShooter();
        if(!this.ports.metadata().has(player, this.metadataName)) return;

        this.ports.metadata().setTrue(projectile, this.metadataName);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        if(this.ports.metadata().has(player, this.metadataName)) {
            this.ports.metadata().remove(player, this.metadataName);
            event.setCancelled(true);
        }
    }
}
