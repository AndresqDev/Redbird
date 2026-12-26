package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.classes.items.ClickableItem;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class Rogue extends PvpClass {

    public static final String BACKSTAB_COOLDOWN_KEY = "BACKSTAB";
    private final List<ClickableItem> clickables;
    private final List<PotionEffect> backstabEffects;

    public Rogue(PvpClassManagerService manager, PvpPorts ports) {
        super(manager, ports, "Rogue", Material.CHAINMAIL_HELMET, Material.CHAINMAIL_CHESTPLATE,
            Material.CHAINMAIL_LEGGINGS, Material.CHAINMAIL_BOOTS);
        this.warmup = ports.settings().rogueWarmup();
        this.clickables = PvpClassUtils.loadClickableItems(this, ports);
        this.backstabEffects = this.loadBackstabEffects();
    }

    public List<ClickableItem> getClickables() {
        return this.clickables;
    }

    public List<PotionEffect> getBackstabEffects() {
        return this.backstabEffects;
    }

    @Override
    public void disable() {
        super.disable();
        this.clickables.clear();
        this.backstabEffects.clear();
    }

    private List<PotionEffect> loadBackstabEffects() {
        List<PotionEffect> effects = new ArrayList<>();
        ConfigurationSection section = this.ports.config().classes()
            .getConfigurationSection("ROGUE_CLASS.BACKSTAB.EFFECTS");

        section.getKeys(false).forEach(effectName -> {
            PotionEffectType type = PotionEffectType.getByName(effectName);
            int duration = section.getInt(effectName + ".DURATION");
            int level = section.getInt(effectName + ".LEVEL");
            effects.add(new PotionEffect(type, duration * 20, level - 1));
        });

        return effects;
    }

    private ClickableItem getClickableItem(ItemStack item) {
        return this.clickables.stream().filter(clickable -> clickable.getItem().getType() == item.getType()
            && clickable.getItem().getDurability() == item.getDurability()).findFirst().orElse(null);
    }

    @EventHandler(ignoreCancelled = true)
    public void onCraftItem(CraftItemEvent event) {
        Player player = (Player) event.getWhoClicked();
        Material type = event.getRecipe().getResult().getType();

        if(type.name().startsWith("CHAINMAIL_")) {
            this.ports.items().updateInventory(player);
        }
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
                + this.ports.messages().text("ROGUE_CLASS.CLICKABLE_COOLDOWN")
                    .replace("<effect>", potionName)
                    .replace("<seconds>", this.ports.timers().cooldownTimeLeft(player, cooldown)));
            return;
        }

        this.applyClickableEffect(player, clickable, false);
        this.ports.timers().activateCooldown(player, cooldown, clickable.getCooldown(),
            this.ports.messages().text("PREFIX")
                + this.ports.messages().text("ROGUE_CLASS.COOLDOWN_EXPIRED").replace("<effect>", potionName), null);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player)) return;

        Player damager = (Player) event.getDamager();
        if(!this.isActive(damager)) return;
        if(damager.getItemInHand().getType() != this.ports.settings().rogueBackstabItem()) return;

        Vector playerDirection = event.getEntity().getLocation().getDirection();
        Vector damagerDirection = damager.getLocation().getDirection();

        if(Math.abs(playerDirection.angle(damagerDirection)) < 1.4) {
            if(this.ports.timers().isCooldownActive(damager, BACKSTAB_COOLDOWN_KEY)) {
                damager.sendMessage(this.ports.messages().text("PREFIX")
                    + this.ports.messages().text("ROGUE_CLASS.BACKSTAB_COOLDOWN")
                        .replace("<seconds>",
                            this.ports.timers().cooldownTimeLeft(damager, BACKSTAB_COOLDOWN_KEY)));
                return;
            }

            event.setDamage(this.ports.settings().rogueBackstabDamage() * 2);
            event.setDamage(DamageModifier.ARMOR, 0);
            damager.playSound(damager.getLocation(), Sound.ITEM_BREAK, 10, 10);
            this.ports.items().removeOneItem(damager);
            this.ports.timers().activateCooldown(damager, BACKSTAB_COOLDOWN_KEY,
                this.ports.settings().rogueBackstabCooldown(),
                this.ports.messages().text("PREFIX")
                    + this.ports.messages().text("ROGUE_CLASS.BACKSTAB_COOLDOWN_EXPIRED"), null);

            if(this.ports.settings().rogueBackstabEffectsEnabled()) {
                for(PotionEffect effect : this.backstabEffects) {
                    this.ports.nms().addPotionEffect(damager, effect);
                }
            }
        }
    }
}
