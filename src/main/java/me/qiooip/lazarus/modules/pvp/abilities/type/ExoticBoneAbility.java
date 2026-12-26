package me.qiooip.lazarus.modules.pvp.abilities.type;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.UUID;

public class ExoticBoneAbility extends AbilityItem implements Listener {

    private int duration;
    private int hits;
    private final String cooldownName;
    private final Table<UUID, UUID, Integer> playerHits;

    public ExoticBoneAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.EXOTIC_BONE, "EXOTIC_BONE", ports, potions);
        this.cooldownName = "ExoticBone";
        this.playerHits = HashBasedTable.create();
        this.overrideActivationMessage();
    }

    @Override
    protected void disable() {
        this.playerHits.clear();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.duration = abilitySection.getInt("DURATION");
        this.hits = abilitySection.getInt("HITS") - 1;
    }

    public void sendActivationMessage(Player player, Player target) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<target>", target.getName())
                .replace("<duration>", AbilityText.formatDurationWords(this.duration * 1000L))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onPlayerItemHit(Player damager, Player target, EntityDamageByEntityEvent event) {
        UUID damagerUuid = damager.getUniqueId();
        UUID targetUuid = target.getUniqueId();

        if(this.playerHits.contains(damagerUuid, targetUuid)) {
            int hitsNeeded = this.playerHits.get(damagerUuid, targetUuid) - 1;

            if(hitsNeeded == 0) {
                this.activateAbilityOnTarget(damager, target);
                this.playerHits.remove(damagerUuid, targetUuid);
                return true;
            }

            this.playerHits.put(damagerUuid, targetUuid, hitsNeeded);
            return false;
        }

        this.playerHits.put(damagerUuid, targetUuid, this.hits);
        return false;
    }

    private void activateAbilityOnTarget(Player damager, Player target) {
        this.ports.timers().activateCooldown(target, this.cooldownName, this.duration,
            this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.EXOTIC_BONE_ABILITY.TARGET_EXPIRED"), null);

        target.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.EXOTIC_BONE_ABILITY.TARGET_ACTIVATED")
                .replace("<player>", damager.getName())
                .replace("<abilityName>", this.displayName)
                .replace("<duration>", AbilityText.formatDurationWords(this.duration * 1000L)));

        this.sendActivationMessage(damager, target);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if(!this.ports.timers().isCooldownActive(player, this.cooldownName)) return;

        event.setCancelled(true);
        player.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.EXOTIC_BONE_ABILITY.CANNOT_INTERACT")
                .replace("<time>", this.ports.timers().cooldownDynamicTimeLeft(player, this.cooldownName)));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if(!this.ports.timers().isCooldownActive(player, this.cooldownName)) return;

        event.setCancelled(true);
        player.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.EXOTIC_BONE_ABILITY.CANNOT_INTERACT")
                .replace("<time>", this.ports.timers().cooldownDynamicTimeLeft(player, this.cooldownName)));
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Result.DENY || !event.hasBlock()) return;
        if(event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if(!this.ports.nms().exoticBoneClickables().contains(event.getClickedBlock().getType())) return;

        Player player = event.getPlayer();
        if(!this.ports.timers().isCooldownActive(player, this.cooldownName)) return;

        event.setCancelled(true);
        player.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.EXOTIC_BONE_ABILITY.CANNOT_INTERACT")
                .replace("<time>", this.ports.timers().cooldownDynamicTimeLeft(player, this.cooldownName)));
    }
}
