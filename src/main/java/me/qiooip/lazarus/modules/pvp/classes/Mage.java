package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpScoreboard;
import me.qiooip.lazarus.modules.pvp.classes.items.MageClickableItem;
import me.qiooip.lazarus.modules.pvp.domain.EnergyPool;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Mage extends PvpClass {

    public static final String COOLDOWN_KEY = "MAGE_BUFF";
    private final Map<UUID, MagePower> magePowers;
    private final List<MageClickableItem> clickables;

    public Mage(PvpClassManagerService manager, PvpPorts ports) {
        super(manager, ports, "Mage", Material.GOLD_HELMET, Material.CHAINMAIL_CHESTPLATE,
            Material.CHAINMAIL_LEGGINGS, Material.GOLD_BOOTS);
        this.warmup = ports.settings().mageWarmup();
        this.magePowers = new HashMap<>();
        this.clickables = PvpClassUtils.loadMageClickableItems(ports);
    }

    public List<MageClickableItem> getClickables() {
        return this.clickables;
    }

    @Override
    public void disable() {
        super.disable();
        this.magePowers.clear();
        this.clickables.clear();
    }

    public Map<UUID, MagePower> getMagePowers() {
        return this.magePowers;
    }

    private MageClickableItem getClickableItem(ItemStack item) {
        return this.clickables.stream().filter(clickable -> clickable.getItem().getType() == item.getType()
            && clickable.getItem().getDurability() == item.getDurability()).findFirst().orElse(null);
    }

    private double getPower(UUID uuid) {
        return this.magePowers.get(uuid).powerSeconds();
    }

    public String getMagePower(UUID uuid) {
        return String.valueOf((double) Math.round(this.getPower(uuid) * 10d) / 10d);
    }

    private void modifyPower(Player player, int amount) {
        this.magePowers.get(player.getUniqueId()).withdrawPower(amount);
    }

    @Override
    public void applyActiveScoreboardLines(Player player, PvpScoreboard scoreboard) {
        super.applyActiveScoreboardLines(player, scoreboard);
        scoreboard.add(this.ports.settings().mageEnergyPlaceholder(), this.getMagePower(player.getUniqueId()));

        if(this.ports.timers().isCooldownActive(player, COOLDOWN_KEY)) {
            scoreboard.add(this.ports.settings().cooldownPlaceholder(),
                this.ports.timers().cooldownTimeLeft(player, COOLDOWN_KEY) + 's');
        }
    }

    private boolean canApplyMageEffect(Player player) {
        if(this.ports.staff().isInStaffModeOrVanished(player)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("MAGE_CLASS.VANISHED_OR_IN_STAFFMODE"));
            return false;
        }

        if(this.ports.timers().isPvpProtActive(player)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("MAGE_CLASS.CAN_NOT_USE_MAGE_WITH_PVP_TIMER"));
            return false;
        }

        if(this.ports.claims().isSafezone(player)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("MAGE_CLASS.CAN_NOT_USE_MAGE_IN_SAFEZONE"));
            return false;
        }

        if(this.ports.sotw().isUnderSotwProtection(player)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("MAGE_CLASS.CAN_NOT_USE_MAGE_WHEN_SOTW_NOT_ENABLED"));
            return false;
        }

        return true;
    }

    private void applyClickableEffect(Player player, PvpFaction faction, MageClickableItem item) {
        if(item.isApplyToHimself()) {
            this.manager.addPotionEffect(player, item.getPotionEffect());
        }

        int amountOfEnemies = 0;
        for(Entity nearby : player.getNearbyEntities(item.getDistance(), item.getDistance(), item.getDistance())) {
            if(!(nearby instanceof Player)) continue;

            Player enemy = (Player) nearby;
            if(this.ports.staff().isInStaffModeOrVanished(enemy)) continue;
            if(this.ports.claims().isSafezone(enemy)) continue;
            if(this.ports.timers().isPvpProtActive(enemy)) continue;

            PvpFaction enemyFaction = this.ports.factions().playerFaction(enemy);
            if(faction != null && (faction.equals(enemyFaction) || faction.isAlly(enemyFaction))) continue;

            amountOfEnemies++;
            this.manager.addPotionEffect(enemy, item.getPotionEffect());
            this.ports.timers().activateCombatTag(enemy.getUniqueId());
            enemy.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("MAGE_CLASS.CLICKABLE_ITEM.MESSAGE_OTHERS")
                    .replace("<effect>", item.getChatColor() + AbilityText.effectName(item.getPotionEffect())));
        }

        player.sendMessage(this.ports.messages().text("PREFIX")
            + this.ports.messages().text("MAGE_CLASS.CLICKABLE_ITEM.MESSAGE_ENEMY")
                .replace("<effect>", item.getChatColor() + AbilityText.effectName(item.getPotionEffect()))
                .replace("<amount>", String.valueOf(amountOfEnemies)));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Event.Result.DENY && event.useItemInHand() == Event.Result.DENY) return;
        if(!this.isActive(event.getPlayer()) || !event.hasItem()) return;
        if(event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        MageClickableItem clickableItem = this.getClickableItem(event.getItem());
        if(clickableItem == null || !this.canApplyMageEffect(player)) return;

        PvpFaction faction = this.ports.factions().playerFaction(player);
        if(this.ports.timers().isCooldownActive(player, COOLDOWN_KEY)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("MAGE_CLASS.CLICKABLE_ITEM.ACTIVE_COOLDOWN")
                    .replace("<seconds>", this.ports.timers().cooldownTimeLeft(player, COOLDOWN_KEY)));
            return;
        }

        int currentPower = (int) this.getPower(player.getUniqueId());
        if(currentPower < clickableItem.getEnergyNeeded()) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("MAGE_CLASS.CLICKABLE_ITEM.NOT_ENOUGH_ENERGY")
                    .replace("<energy>", String.valueOf(clickableItem.getEnergyNeeded()))
                    .replace("<currentEnergy>", String.valueOf(currentPower)));
            return;
        }

        if(this.ports.settings().mageCombatTagOnClickableItem()) {
            this.ports.timers().activateCombatTag(player.getUniqueId());
        }

        this.modifyPower(player, clickableItem.getEnergyNeeded());
        this.ports.items().removeOneItem(player);

        this.ports.timers().activateCooldown(player, COOLDOWN_KEY, clickableItem.getCooldown(),
            this.ports.messages().text("PREFIX")
                + this.ports.messages().text("MAGE_CLASS.CLICKABLE_ITEM.COOLDOWN_EXPIRED"), null);

        this.applyClickableEffect(player, faction, clickableItem);
    }

    public static class MagePower {

        private final EnergyPool energy;

        public MagePower(PvpPorts ports) {
            this.energy = new EnergyPool(ports.clock(), ports.settings().mageMaxEnergy());
        }

        double powerSeconds() {
            return this.energy.powerSeconds();
        }

        void withdrawPower(int amount) {
            this.energy.withdraw(amount);
        }
    }
}
