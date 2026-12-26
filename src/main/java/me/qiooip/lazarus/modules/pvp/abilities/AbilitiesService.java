package me.qiooip.lazarus.modules.pvp.abilities;

import me.qiooip.lazarus.modules.pvp.abilities.type.AggressivePearlAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.AntiAbilityBallAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.AntiRedstoneAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.AntiTrapStarAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.CocaineAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.ComboAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.DecoyAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.ExoticBoneAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.FakePearlAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.FastPearlAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.GuardianAngelAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.InvisibilityAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.LoggerBaitAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.LuckyIngotAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.PocketBardAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.PotionCounterAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.PrePearlAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.RageAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.RageBrickAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.RocketAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.ScramblerAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.SecondChanceAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.StarvationFleshAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.SwitchStickAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.SwitcherAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.TankIngotAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.WebGunAbility;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import me.qiooip.lazarus.modules.pvp.api.PvpVisibility;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class AbilitiesService implements Listener, AbilityLookup, PvpVisibility {

    private final PvpPorts ports;
    private final PvpPotions potions;
    private final ListenerRegistrar listenerRegistrar;
    private final Map<Integer, AbilityItem> abilityItems;
    private final Map<AbilityType, AbilityItem> enabledAbilities;
    private final List<Listener> registeredListeners;
    private boolean started;

    public AbilitiesService(PvpPorts ports, PvpPotions potions, ListenerRegistrar listenerRegistrar) {
        this.ports = Objects.requireNonNull(ports, "ports");
        this.potions = Objects.requireNonNull(potions, "potions");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.abilityItems = new HashMap<>();
        this.enabledAbilities = new EnumMap<>(AbilityType.class);
        this.registeredListeners = new ArrayList<>();
        this.setupAbilityItems();
    }

    private void setupAbilityItems() {
        this.loadAbility(new AggressivePearlAbility(this.ports, this.potions));
        this.loadAbility(new AntiAbilityBallAbility(this.ports, this.potions));
        this.loadAbility(new AntiRedstoneAbility(this.ports, this.potions));
        this.loadAbility(new AntiTrapStarAbility(this.ports, this.potions));
        this.loadAbility(new CocaineAbility(this.ports, this.potions));
        this.loadAbility(new ComboAbility(this.ports, this.potions));
        this.loadAbility(new DecoyAbility(this.ports, this.potions));
        this.loadAbility(new ExoticBoneAbility(this.ports, this.potions));
        this.loadAbility(new FakePearlAbility(this.ports, this.potions));
        this.loadAbility(new FastPearlAbility(this.ports, this.potions));
        this.loadAbility(new GuardianAngelAbility(this.ports, this.potions));
        this.loadAbility(new InvisibilityAbility(this.ports, this.potions));
        this.loadAbility(new LoggerBaitAbility(this.ports, this.potions, this));
        this.loadAbility(new LuckyIngotAbility(this.ports, this.potions));
        this.loadAbility(new PocketBardAbility(this.ports, this.potions));
        this.loadAbility(new PotionCounterAbility(this.ports, this.potions));
        this.loadAbility(new PrePearlAbility(this.ports, this.potions));
        this.loadAbility(new RageAbility(this.ports, this.potions));
        this.loadAbility(new RageBrickAbility(this.ports, this.potions));
        this.loadAbility(new RocketAbility(this.ports, this.potions));
        this.loadAbility(new ScramblerAbility(this.ports, this.potions));
        this.loadAbility(new SecondChanceAbility(this.ports, this.potions));
        this.loadAbility(new StarvationFleshAbility(this.ports, this.potions));
        this.loadAbility(new SwitcherAbility(this.ports, this.potions));
        this.loadAbility(new SwitchStickAbility(this.ports, this.potions));
        this.loadAbility(new TankIngotAbility(this.ports, this.potions));
        this.loadAbility(new WebGunAbility(this.ports, this.potions));
    }

    public void start() {
        if(this.started) return;

        for(AbilityItem ability : this.enabledAbilities.values()) {
            if(!(ability instanceof Listener)) continue;

            Listener listener = (Listener) ability;
            this.listenerRegistrar.register(listener);
            this.registeredListeners.add(listener);
        }

        this.listenerRegistrar.register(this);
        this.registeredListeners.add(this);
        this.started = true;
    }

    public void stop() {
        if(this.started) {
            for(Listener listener : this.registeredListeners) {
                this.listenerRegistrar.unregister(listener);
            }
            this.registeredListeners.clear();
            this.started = false;
        }

        this.disable();
    }

    public void disable() {
        for(AbilityItem ability : this.enabledAbilities.values()) {
            ability.disable();
        }
        this.abilityItems.clear();
        this.enabledAbilities.clear();
    }

    public void loadAbility(AbilityItem abilityItem) {
        if(!abilityItem.isEnabled()) return;

        Integer itemHash = this.calculateItemHash(abilityItem.getItem().getItemMeta());
        this.abilityItems.put(itemHash, abilityItem);
        this.enabledAbilities.put(abilityItem.getType(), abilityItem);
    }

    private int calculateItemHash(ItemMeta itemMeta) {
        return Objects.hash(itemMeta.getDisplayName(), itemMeta.getLore());
    }

    public Map<Integer, AbilityItem> getAbilityItems() {
        return this.abilityItems;
    }

    public Map<AbilityType, AbilityItem> getEnabledAbilities() {
        return this.enabledAbilities;
    }

    @Override
    public AbilityItem getAbilityItemByType(AbilityType type) {
        return this.enabledAbilities.get(type);
    }

    public AbilityItem getAbilityItem(ItemStack itemStack) {
        if(!itemStack.hasItemMeta()) return null;

        ItemMeta itemMeta = itemStack.getItemMeta();
        if(!itemMeta.hasDisplayName() || !itemMeta.hasLore()) return null;

        return this.abilityItems.get(this.calculateItemHash(itemMeta));
    }

    public boolean isAbilityItem(ItemStack itemStack) {
        return this.abilityItems.containsKey(this.calculateItemHash(itemStack.getItemMeta()));
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Result.DENY && event.useItemInHand() == Result.DENY) return;
        if(event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if(!event.hasItem() || !event.getItem().hasItemMeta()) return;

        Player player = event.getPlayer();
        if(event.getItem().getType() == Material.ENDER_PEARL && player.getGameMode() == GameMode.CREATIVE) return;

        ItemMeta itemMeta = event.getItem().getItemMeta();
        if(!itemMeta.hasDisplayName() || !itemMeta.hasLore()) return;

        AbilityItem ability = this.abilityItems.get(this.calculateItemHash(itemMeta));
        if(ability == null) return;

        boolean cancelled = this.ports.events().fireAbilityActivated(player, player.getLocation(), ability,
            ability.isProjectileAbility());

        if(cancelled) {
            event.setUseItemInHand(Result.DENY);
            return;
        }

        if(this.ports.timers().isGlobalActive(player)) {
            player.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.GLOBAL_COOLDOWN.ACTIVE")
                    .replace("<time>", this.ports.timers().globalTimeLeft(player)));
            event.setCancelled(true);
            return;
        }

        if(this.ports.timers().isAbilityActive(player, ability.getType())) {
            player.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.ABILITY_COOLDOWN.ACTIVE")
                    .replace("<ability>", ability.getDisplayName())
                    .replace("<time>", this.ports.timers().abilityDynamicTimeLeft(player, ability.getType())));
            event.setCancelled(true);
            return;
        }

        if(ability.onItemClick(player, event)) {
            ability.sendActivationMessage(player);
            ability.removeOneItem(player);
            this.ports.timers().activateGlobal(player);
            this.ports.timers().activateAbility(player, ability.getType(), ability.getCooldown(),
                this.ports.messages().text("ABILITIES_PREFIX")
                    + this.ports.messages().text("ABILITIES.ABILITY_COOLDOWN.EXPIRED")
                        .replace("<ability>", ability.getDisplayName()));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player)) return;

        Player damager = (Player) event.getDamager();
        ItemStack item = damager.getItemInHand();
        if(item == null || !item.hasItemMeta()) return;

        ItemMeta itemMeta = item.getItemMeta();
        if(!itemMeta.hasDisplayName() || !itemMeta.hasLore()) return;

        AbilityItem ability = this.abilityItems.get(this.calculateItemHash(itemMeta));
        if(ability == null) return;

        boolean cancelled = this.ports.events().fireAbilityActivated(damager, damager.getLocation(), ability,
            ability.isProjectileAbility());
        if(cancelled) return;

        if(this.ports.timers().isGlobalActive(damager)) {
            damager.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.GLOBAL_COOLDOWN.ACTIVE")
                    .replace("<time>", this.ports.timers().globalTimeLeft(damager)));
            return;
        }

        if(this.ports.timers().isAbilityActive(damager, ability.getType())) {
            damager.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.ABILITY_COOLDOWN.ACTIVE")
                    .replace("<ability>", ability.getDisplayName())
                    .replace("<time>", this.ports.timers().abilityDynamicTimeLeft(damager, ability.getType())));
            return;
        }

        if(ability.onPlayerItemHit(damager, (Player) event.getEntity(), event)) {
            ability.sendActivationMessage(damager);
            ability.removeOneItem(damager);
            this.ports.timers().activateGlobal(damager);
            this.ports.timers().activateAbility(damager, ability.getType(), ability.getCooldown(),
                this.ports.messages().text("ABILITIES_PREFIX")
                    + this.ports.messages().text("ABILITIES.ABILITY_COOLDOWN.EXPIRED")
                        .replace("<ability>", ability.getDisplayName()));
        }
    }

    public int enderPearlCooldown(Player player, ItemStack itemInHand, int defaultCooldown) {
        int cooldown = defaultCooldown;
        AbilityItem abilityItem = this.getAbilityItem(itemInHand);

        if(abilityItem instanceof FastPearlAbility) {
            FastPearlAbility fastPearl = (FastPearlAbility) abilityItem;
            if(fastPearl.hasFastPearlMetadata(player)) {
                cooldown = fastPearl.getReducedDuration();
            }
            fastPearl.removeFastPearlMetadata(player);
        }

        return cooldown;
    }

    public boolean enderPearlActivatesTimer(ItemStack itemInHand) {
        AbilityItem abilityItem = this.getAbilityItem(itemInHand);
        return !(abilityItem instanceof FakePearlAbility)
            || ((FakePearlAbility) abilityItem).isActivateEnderpearlTimer();
    }

    public ItemStack refundEnderPearlAbility(Player player, String abilityType) {
        AbilityType type = AbilityType.valueOf(abilityType);
        AbilityItem ability = this.enabledAbilities.get(type);

        this.ports.timers().cancelGlobal(player);
        this.ports.timers().cancelAbility(player, type);
        return ability.getItem();
    }

    @Override
    public boolean isArmorHidden(Player player) {
        AbilityItem invisibility = this.enabledAbilities.get(AbilityType.INVISIBILITY);
        if(invisibility instanceof InvisibilityAbility
            && ((InvisibilityAbility) invisibility).getPlayers().contains(player.getUniqueId())) {
            return true;
        }

        AbilityItem decoy = this.enabledAbilities.get(AbilityType.DECOY);
        return decoy instanceof DecoyAbility
            && ((DecoyAbility) decoy).getPlayers().contains(player.getUniqueId());
    }

    @Override
    public void reapplyHiddenArmor(Player viewer) {
        AbilityItem invisibility = this.enabledAbilities.get(AbilityType.INVISIBILITY);
        if(invisibility instanceof InvisibilityAbility) {
            ((InvisibilityAbility) invisibility).hidePlayers(viewer);
        }

        AbilityItem decoy = this.enabledAbilities.get(AbilityType.DECOY);
        if(decoy instanceof DecoyAbility) {
            ((DecoyAbility) decoy).hidePlayers(viewer);
        }
    }
}
