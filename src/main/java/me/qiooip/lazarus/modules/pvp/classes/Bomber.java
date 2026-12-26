package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpScoreboard;
import me.qiooip.lazarus.modules.pvp.classes.items.BomberTntGun;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class Bomber extends PvpClass {

    public static final String COOLDOWN_KEY = "BOMBER_TNT_GUN";
    public static final String TNT_METADATA = "BOMBER_TNT";
    private final BomberTntGun tntGun;

    public Bomber(PvpClassManagerService manager, PvpPorts ports) {
        super(manager, ports, "Bomber", Material.GOLD_HELMET, Material.DIAMOND_CHESTPLATE,
            Material.DIAMOND_LEGGINGS, Material.GOLD_BOOTS);
        this.warmup = ports.settings().bomberWarmup();
        this.tntGun = PvpClassUtils.loadBomberTntGun(ports);
    }

    public BomberTntGun getTntGun() {
        return this.tntGun;
    }

    public boolean isTntGun(ItemStack item) {
        return this.tntGun != null && this.tntGun.getItem().getType() == item.getType()
            && this.tntGun.getItem().getDurability() == item.getDurability();
    }

    private boolean canShootTnt(Player player) {
        if(this.ports.staff().isInStaffModeOrVanished(player)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("BOMBER_CLASS.VANISHED_OR_IN_STAFFMODE"));
            return false;
        }

        if(this.ports.timers().isPvpProtActive(player)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("BOMBER_CLASS.CAN_NOT_SHOOT_TNT_WITH_PVP_TIMER"));
            return false;
        }

        if(this.ports.claims().isSafezone(player)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("BOMBER_CLASS.CAN_NOT_SHOOT_TNT_IN_SAFEZONE"));
            return false;
        }

        if(this.ports.sotw().isUnderSotwProtection(player)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("BOMBER_CLASS.CAN_NOT_SHOOT_TNT_WHEN_SOTW_NOT_ENABLED"));
            return false;
        }

        return true;
    }

    private void shootTntGun(Player player) {
        TNTPrimed tnt = player.getWorld().spawn(player.getEyeLocation(), TNTPrimed.class);
        tnt.setFuseTicks(this.tntGun.getFuseTicks());
        tnt.setVelocity(player.getLocation().getDirection().multiply(this.tntGun.getTntVelocity()));
        this.ports.metadata().setTrue(tnt, TNT_METADATA);

        if(this.ports.settings().bomberCombatTagOnTntUse()) {
            this.ports.timers().activateCombatTag(player.getUniqueId());
        }
    }

    @Override
    public void applyActiveScoreboardLines(Player player, PvpScoreboard scoreboard) {
        super.applyActiveScoreboardLines(player, scoreboard);

        if(this.ports.timers().isCooldownActive(player, COOLDOWN_KEY)) {
            scoreboard.add(this.ports.settings().cooldownPlaceholder(),
                this.ports.timers().cooldownTimeLeft(player, COOLDOWN_KEY) + 's');
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Event.Result.DENY && event.useItemInHand() == Event.Result.DENY) return;
        if(!this.isActive(event.getPlayer()) || !event.hasItem()) return;
        if(event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if(!this.isTntGun(event.getItem()) || !this.canShootTnt(player)) return;

        if(this.ports.timers().isCooldownActive(player, COOLDOWN_KEY)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("BOMBER_CLASS.TNT_GUN.ACTIVE_COOLDOWN")
                    .replace("<seconds>", this.ports.timers().cooldownTimeLeft(player, COOLDOWN_KEY)));
            return;
        }

        this.shootTntGun(player);
        this.ports.timers().activateCooldown(player, COOLDOWN_KEY, this.tntGun.getCooldown(),
            this.ports.messages().text("PREFIX")
                + this.ports.messages().text("BOMBER_CLASS.TNT_GUN.COOLDOWN_EXPIRED"), null);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof TNTPrimed)) return;

        TNTPrimed tnt = (TNTPrimed) event.getDamager();
        if(!this.ports.metadata().has(tnt, TNT_METADATA)) return;

        Player player = (Player) event.getEntity();
        this.ports.metadata().setTrue(player, TNT_METADATA);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerVelocity(PlayerVelocityEvent event) {
        Player player = event.getPlayer();
        if(!this.ports.metadata().has(player, TNT_METADATA)) return;

        Vector velocity = event.getVelocity().normalize();
        Vector newVelocity = velocity.setY(Math.min(Math.pow(velocity.getY()
            + this.tntGun.getKbYMultiplier(), 1.2), this.tntGun.getKbMaxY()));

        this.ports.metadata().remove(player, TNT_METADATA);
        player.setVelocity(newVelocity);
        event.setCancelled(true);
    }
}
