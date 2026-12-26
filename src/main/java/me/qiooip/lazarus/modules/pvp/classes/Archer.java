package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.classes.items.ClickableItem;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;

import java.util.List;

public class Archer extends PvpClass implements Listener {

    private static final String ARROW_FORCE_METADATA = "arrowForce";
    private final List<ClickableItem> clickables;

    public Archer(PvpClassManagerService manager, PvpPorts ports) {
        super(manager, ports, "Archer", Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE,
            Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS);
        this.warmup = ports.settings().archerWarmup();
        this.clickables = PvpClassUtils.loadClickableItems(this, ports);
    }

    public List<ClickableItem> getClickables() {
        return this.clickables;
    }

    @Override
    public void disable() {
        super.disable();
        this.clickables.clear();
    }

    private ClickableItem getClickableItem(ItemStack item) {
        return this.clickables.stream().filter(clickable -> clickable.getItem().getType() == item.getType()
            && clickable.getItem().getDurability() == item.getDurability()).findFirst().orElse(null);
    }

    private void archerTagPlayer(Player tagger, Player player) {
        this.ports.timers().activateArcherTag(player.getUniqueId());
        this.ports.scoreboards().updateTabRelations(player, false);

        player.sendMessage(this.ports.messages().text("PREFIX")
            + this.ports.messages().text("ARCHER_TAG.TAGGED_VICTIM")
                .replace("<player>", tagger.getName())
                .replace("<seconds>", String.valueOf(this.ports.settings().archerTagDuration())));

        tagger.sendMessage(this.ports.messages().text("PREFIX")
            + this.ports.messages().text("ARCHER_TAG.TAGGED_TAGGER")
                .replace("<victim>", player.getName())
                .replace("<seconds>", String.valueOf(this.ports.settings().archerTagDuration())));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Result.DENY && event.useItemInHand() == Result.DENY) return;
        if(!this.isActive(event.getPlayer()) || !event.hasItem()) return;
        if(event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ClickableItem clickable = this.getClickableItem(event.getItem());
        if(clickable == null) return;

        String cooldown = clickable.getItem().getType().name();
        String potionName = AbilityText.effectName(clickable.getPotionEffect());
        Player player = event.getPlayer();

        if(this.ports.timers().isCooldownActive(player, cooldown)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("ARCHER_CLASS.CLICKABLE_COOLDOWN")
                    .replace("<effect>", potionName)
                    .replace("<seconds>", this.ports.timers().cooldownTimeLeft(player, cooldown)));
            return;
        }

        this.applyClickableEffect(player, clickable, true);
        this.ports.timers().activateCooldown(player, cooldown, clickable.getCooldown(),
            this.ports.messages().text("PREFIX")
                + this.ports.messages().text("ARCHER_CLASS.COOLDOWN_EXPIRED").replace("<effect>", potionName), null);
    }

    @EventHandler
    public void onEntityShootBow(EntityShootBowEvent event) {
        if(!(event.getEntity() instanceof Player)) return;
        this.ports.metadata().setFloat(event.getProjectile(), ARROW_FORCE_METADATA, event.getForce());
    }

    private Player getArrowShooter(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();
        if(!(damager instanceof Arrow)) return null;

        ProjectileSource shooter = ((Arrow) damager).getShooter();
        return shooter instanceof Player ? (Player) shooter : null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player shooter = this.getArrowShooter(event);
        if(shooter == null || shooter == event.getEntity() || !this.isActive(shooter)) return;

        Player player = (Player) event.getEntity();
        if(this.isActive(player) && !this.ports.settings().archerTagCanTagOtherArchers()) return;

        float arrowForce = this.ports.metadata().getFloat(event.getDamager(), ARROW_FORCE_METADATA);
        if(this.ports.settings().archerTagRequireFullForce() && arrowForce < 0.5F) return;

        this.archerTagPlayer(shooter, player);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        if(!this.ports.timers().isArcherTagActive(player)) return;

        event.setDamage(event.getDamage() * this.ports.settings().archerTagDamageMultiplier());
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        this.ports.timers().cancelArcherTag(event.getPlayer());
        this.ports.scoreboards().updateTabRelations(event.getPlayer(), false);
    }
}
