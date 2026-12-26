package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpScoreboard;
import me.qiooip.lazarus.modules.pvp.api.PvpTask;
import me.qiooip.lazarus.modules.pvp.classes.items.BardClickableItem;
import me.qiooip.lazarus.modules.pvp.classes.items.BardHoldableItem;
import me.qiooip.lazarus.modules.pvp.domain.EnergyPool;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Bard extends PvpClass {

    public static final String COOLDOWN_KEY = "BARD_BUFF";
    private final Map<UUID, BardPower> bardPowers;
    private final List<BardClickableItem> clickables;
    private final List<BardHoldableItem> holdables;
    private final Map<UUID, Long> messageDelays;
    private final PvpTask holdableTask;

    public Bard(PvpClassManagerService manager, PvpPorts ports) {
        super(manager, ports, "Bard", Material.GOLD_HELMET, Material.GOLD_CHESTPLATE,
            Material.GOLD_LEGGINGS, Material.GOLD_BOOTS);
        this.warmup = ports.settings().bardWarmup();
        this.bardPowers = new HashMap<>();
        this.clickables = PvpClassUtils.loadBardClickableItems(ports);
        this.holdables = PvpClassUtils.loadBardHoldableItems(ports);
        this.messageDelays = new HashMap<>();
        this.holdableTask = ports.scheduler().runSyncTimer(this::runHoldableTask, 0L, 20L);
    }

    public List<BardClickableItem> getClickables() {
        return this.clickables;
    }

    public List<BardHoldableItem> getHoldables() {
        return this.holdables;
    }

    @Override
    public void disable() {
        super.disable();
        this.bardPowers.clear();
        this.clickables.clear();
        this.holdables.clear();
        this.messageDelays.clear();
        this.holdableTask.cancel();
    }

    public Map<UUID, BardPower> getBardPowers() {
        return this.bardPowers;
    }

    private BardClickableItem getClickableItem(ItemStack item) {
        return this.clickables.stream().filter(clickable -> clickable.getItem().getType() == item.getType()
            && clickable.getItem().getDurability() == item.getDurability()).findFirst().orElse(null);
    }

    private BardHoldableItem getHoldableItem(ItemStack item) {
        return this.holdables.stream().filter(holdable -> holdable.getItem().getType() == item.getType()
            && holdable.getItem().getDurability() == item.getDurability()).findFirst().orElse(null);
    }

    private double getPower(UUID uuid) {
        return this.bardPowers.get(uuid).powerSeconds();
    }

    public String getBardPower(UUID uuid) {
        return String.valueOf((double) Math.round(this.getPower(uuid) * 10d) / 10d);
    }

    private void modifyPower(Player player, int amount) {
        this.bardPowers.get(player.getUniqueId()).withdrawPower(amount);
    }

    private void applyHoldableEffect(Player player, PvpFaction faction, BardHoldableItem item) {
        PotionEffect effect = item.getPotionEffect();

        if(faction == null) {
            if(!item.isCanBardHimself()) return;
            this.manager.addPotionEffect(player, effect);
            return;
        }

        for(Player member : faction.onlinePlayers()) {
            if(player.getWorld() != member.getWorld() || (!item.isCanBardHimself() && player == member)) continue;
            if(player.getLocation().distanceSquared(member.getLocation()) > item.getDistanceSquared()) continue;

            this.manager.addPotionEffect(member, effect);
        }
    }

    private void applyClickableEffect(Player player, PvpFaction faction, BardClickableItem item) {
        if(item.isApplyToEnemy()) {
            this.manager.addPotionEffect(player, item.getPotionEffect());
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
                    + this.ports.messages().text("BARD_CLASS.CLICKABLE_ITEM.MESSAGE_OTHERS")
                        .replace("<effect>", item.getChatColor() + AbilityText.effectName(item.getPotionEffect())));
            }

            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("BARD_CLASS.CLICKABLE_ITEM.MESSAGE_ENEMY")
                    .replace("<effect>", item.getChatColor() + AbilityText.effectName(item.getPotionEffect()))
                    .replace("<amount>", String.valueOf(amountOfEnemies)));
        } else {
            if(faction != null) {
                int amountOfTeammates = 0;
                for(Player member : faction.onlinePlayers()) {
                    if(player.getWorld() != member.getWorld() || (!item.isCanBardHimself() && player == member)) continue;
                    if(player.getLocation().distanceSquared(member.getLocation()) > item.getDistanceSquared()) continue;

                    this.manager.addPotionEffect(member, item.getPotionEffect());
                    if(member != player) {
                        amountOfTeammates++;
                        member.sendMessage(this.ports.messages().text("PREFIX")
                            + this.ports.messages().text("BARD_CLASS.CLICKABLE_ITEM.MESSAGE_OTHERS")
                                .replace("<effect>", item.getChatColor()
                                    + AbilityText.effectName(item.getPotionEffect())));
                    }
                }

                player.sendMessage(this.ports.messages().text("PREFIX")
                    + this.ports.messages().text("BARD_CLASS.CLICKABLE_ITEM.MESSAGE_FRIENDLY")
                        .replace("<effect>", item.getChatColor() + AbilityText.effectName(item.getPotionEffect()))
                        .replace("<amount>", String.valueOf(amountOfTeammates)));
            } else {
                if(!item.isCanBardHimself()) {
                    player.sendMessage(this.ports.messages().text("PREFIX")
                        + this.ports.messages().text("BARD_CLASS.CAN_NOT_BARD_TO_YOURSELF"));
                    return;
                }

                player.sendMessage(this.ports.messages().text("PREFIX")
                    + this.ports.messages().text("BARD_CLASS.CLICKABLE_ITEM.MESSAGE_OTHERS")
                        .replace("<effect>", item.getChatColor() + AbilityText.effectName(item.getPotionEffect())));
                this.manager.addPotionEffect(player, item.getPotionEffect());
            }
        }
    }

    private boolean canBard(Player player, boolean holdable) {
        if(this.ports.staff().isInStaffModeOrVanished(player)) {
            this.sendDelayedMessage(player,
                this.ports.messages().text("PREFIX") + this.ports.messages().text("BARD_CLASS.VANISHED_OR_IN_STAFFMODE"),
                holdable);
            return false;
        }

        if(this.ports.timers().isPvpProtActive(player)) {
            this.sendDelayedMessage(player,
                this.ports.messages().text("PREFIX") + this.ports.messages().text("BARD_CLASS.CAN_NOT_BARD_WITH_PVP_TIMER"),
                holdable);
            return false;
        }

        if(this.ports.claims().isSafezone(player)) {
            this.sendDelayedMessage(player,
                this.ports.messages().text("PREFIX") + this.ports.messages().text("BARD_CLASS.CAN_NOT_BARD_IN_SAFEZONE"),
                holdable);
            return false;
        }

        if(this.ports.sotw().isUnderSotwProtection(player)) {
            this.sendDelayedMessage(player,
                this.ports.messages().text("PREFIX")
                    + this.ports.messages().text("BARD_CLASS.CAN_NOT_BARD_WHEN_SOTW_NOT_ENABLED"), holdable);
            return false;
        }

        return true;
    }

    protected void sendDelayedMessage(Player player, String message, boolean holdable) {
        if(!holdable) {
            player.sendMessage(message);
            return;
        }

        long now = this.ports.clock().currentTimeMillis();
        Long delay = this.messageDelays.get(player.getUniqueId());
        if(delay != null && delay - now > 0) return;

        player.sendMessage(message);
        this.messageDelays.put(player.getUniqueId(), now + 4000L);
    }

    public void removePlayerMessageDelays(Player player) {
        this.messageDelays.remove(player.getUniqueId());
    }

    @Override
    public void applyActiveScoreboardLines(Player player, PvpScoreboard scoreboard) {
        super.applyActiveScoreboardLines(player, scoreboard);
        scoreboard.add(this.ports.settings().bardEnergyPlaceholder(), this.getBardPower(player.getUniqueId()));

        if(this.ports.timers().isCooldownActive(player, COOLDOWN_KEY)) {
            scoreboard.add(this.ports.settings().cooldownPlaceholder(),
                this.ports.timers().cooldownTimeLeft(player, COOLDOWN_KEY) + 's');
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        if(!this.isActive(player)) return;

        BardHoldableItem holdableItem = this.getHoldableItem(player.getItemInHand());
        if(holdableItem == null || !this.canBard(player, true)) return;

        PvpFaction faction = this.ports.factions().playerFaction(player);
        this.applyHoldableEffect(player, faction, holdableItem);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Result.DENY && event.useItemInHand() == Result.DENY) return;
        if(!this.isActive(event.getPlayer()) || !event.hasItem()) return;
        if(event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        BardClickableItem clickableItem = this.getClickableItem(event.getItem());
        if(clickableItem == null || !this.canBard(player, false)) return;

        PvpFaction faction = this.ports.factions().playerFaction(player);
        if(this.ports.timers().isCooldownActive(player, COOLDOWN_KEY)) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("BARD_CLASS.CLICKABLE_ITEM.ACTIVE_COOLDOWN")
                    .replace("<seconds>", this.ports.timers().cooldownTimeLeft(player, COOLDOWN_KEY)));
            return;
        }

        int currentPower = (int) this.getPower(player.getUniqueId());
        if(currentPower < clickableItem.getEnergyNeeded()) {
            player.sendMessage(this.ports.messages().text("PREFIX")
                + this.ports.messages().text("BARD_CLASS.CLICKABLE_ITEM.NOT_ENOUGH_ENERGY")
                    .replace("<energy>", String.valueOf(clickableItem.getEnergyNeeded()))
                    .replace("<currentEnergy>", String.valueOf(currentPower)));
            return;
        }

        if(this.ports.settings().bardCombatTagOnClickableItem() || clickableItem.isApplyToEnemy()) {
            this.ports.timers().activateCombatTag(player.getUniqueId());
        }

        this.modifyPower(player, clickableItem.getEnergyNeeded());
        this.ports.items().removeOneItem(player);

        this.ports.timers().activateCooldown(player, COOLDOWN_KEY, clickableItem.getCooldown(),
            this.ports.messages().text("PREFIX")
                + this.ports.messages().text("BARD_CLASS.CLICKABLE_ITEM.COOLDOWN_EXPIRED"), null);

        this.applyClickableEffect(player, faction, clickableItem);
    }

    private void runHoldableTask() {
        for(UUID uuid : this.getPlayers()) {
            Player player = this.ports.players().getPlayer(uuid);
            if(player == null) continue;

            BardHoldableItem holdableItem = this.getHoldableItem(player.getItemInHand());
            if(holdableItem == null || !this.canBard(player, true)) continue;

            PvpFaction faction = this.ports.factions().playerFaction(player);
            this.applyHoldableEffect(player, faction, holdableItem);
        }
    }

    public static class BardPower {

        private final EnergyPool energy;

        public BardPower(PvpPorts ports) {
            this.energy = new EnergyPool(ports.clock(), ports.settings().bardMaxEnergy());
        }

        double powerSeconds() {
            return this.energy.powerSeconds();
        }

        void withdrawPower(int amount) {
            this.energy.withdraw(amount);
        }
    }
}
