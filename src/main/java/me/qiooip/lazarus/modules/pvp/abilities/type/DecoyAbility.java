package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DecoyAbility extends AbilityItem implements Listener {

    private final Set<UUID> players;
    private final Set<UUID> offline;
    private final String cooldownName;
    private int duration;

    public DecoyAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.DECOY, "DECOY", ports, potions);
        this.cooldownName = "Decoy";
        this.players = new HashSet<>();
        this.offline = new HashSet<>();
    }

    @Override
    protected void disable() {
        this.players.clear();
        this.offline.clear();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.duration = abilitySection.getInt("DURATION") * 20;
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        this.hidePlayer(player, true);
        event.setCancelled(true);
        return true;
    }

    public void hidePlayer(Player player, boolean forced) {
        this.ports.nms().updateArmor(player, true);

        if(forced) {
            String message = this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.DECOY_ABILITY.BECOME_VISIBLE_ON_EXPIRE");
            this.ports.timers().activateCooldown(player, this.cooldownName, this.duration, message,
                () -> this.ports.scheduler().sync(() -> this.showPlayer(player)));
        }

        this.players.add(player.getUniqueId());
    }

    public void hidePlayers(Player viewer) {
        String worldName = viewer.getWorld().getName();

        for(UUID uuid : this.players) {
            Player online = this.ports.players().getPlayer(uuid);
            if(!worldName.equals(online.getWorld().getName())) continue;

            this.ports.nms().updateArmorFor(viewer, online, true);
        }
    }

    private void showPlayer(Player player) {
        this.players.remove(player.getUniqueId());
        this.ports.nms().updateArmor(player, false);
    }

    public Set<UUID> getPlayers() {
        return this.players;
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntityEvent(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player target = (Player) event.getEntity();
        if(this.players.contains(target.getUniqueId())) {
            this.showPlayer(target);
            this.ports.timers().cancelCooldown(target, this.cooldownName);
            target.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.DECOY_ABILITY.BECOME_VISIBLE_ON_DAMAGE"));
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if(this.players.contains(player.getUniqueId())) {
            this.showPlayer(player);
            this.offline.add(player.getUniqueId());
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if(this.offline.remove(player.getUniqueId())) {
            this.hidePlayer(player, false);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if(this.players.contains(player.getUniqueId())) {
            this.showPlayer(player);
        }
    }
}
