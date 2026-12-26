package me.qiooip.lazarus.modules.pvp.abilities;

import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public abstract class AbilityItem {

    protected final AbilityType type;
    protected final String configSection;
    protected final PvpPorts ports;
    protected final PvpPotions potions;

    protected String displayName;
    protected int cooldown;
    protected boolean enabled;
    protected ItemStack item;
    protected boolean removeOneItem;
    protected boolean projectileAbility;

    private boolean overrideActivationMessage;
    protected List<String> activationMessage;

    private final Map<UUID, Long> messageDelays;

    protected AbilityItem(AbilityType type, String configSection, PvpPorts ports, PvpPotions potions) {
        this.type = type;
        this.configSection = configSection;
        this.ports = ports;
        this.potions = potions;
        this.removeOneItem = true;
        this.messageDelays = new HashMap<>();

        this.loadAbilityData();
        this.loadActivationMessage();
    }

    public void loadAbilityData() {
        ConfigurationSection section = this.ports.config().abilities().getConfigurationSection(this.configSection);

        if(section == null) {
            this.ports.server().log("&7- &cCould not load configuration for '&4" + this.type.getName() + "&c'");
            return;
        }

        ConfigurationSection itemSection = section.getConfigurationSection("ITEM");
        ItemStack itemStack = this.ports.items().parseItem(itemSection.getString("MATERIAL_ID"));

        if(itemStack == null) {
            this.ports.server().log("&cCould not parse ability item for '&4" + this.type.getName() + "&c'");
            return;
        }

        this.item = this.ports.items().createItem(itemStack, itemSection.getString("NAME"),
            itemSection.getStringList("LORE"), itemSection.getBoolean("ENCHANTED_GLOW"));
        this.cooldown = section.getInt("COOLDOWN");
        this.enabled = section.getBoolean("ENABLED");
        this.displayName = AbilityText.translate(section.getString("DISPLAY_NAME"));
        this.type.setDisplayName(this.displayName);

        this.loadAdditionalData(section);
    }

    private void loadActivationMessage() {
        this.activationMessage = this.ports.messages().lines("ABILITIES." + this.configSection + "_ABILITY.ACTIVATED");
    }

    protected void disable() {
    }

    protected void sendDelayedMessage(Player player, String message) {
        long now = this.ports.clock().currentTimeMillis();
        Long delay = this.messageDelays.get(player.getUniqueId());

        if(delay != null && delay - now > 0) return;

        player.sendMessage(message);
        this.messageDelays.put(player.getUniqueId(), now + 1000L);
    }

    public void sendActivationMessage(Player player) {
        if(this.overrideActivationMessage) return;

        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    protected void addEffects(Player player, List<PotionEffect> effects) {
        for(PotionEffect effect : effects) {
            this.potions.addPotionEffect(player, effect);
        }
    }

    public void handleAbilityRefund(Player player, String message) {
        this.ports.timers().cancelGlobal(player);
        this.ports.timers().cancelAbility(player, this.type);

        player.getInventory().addItem(this.item);

        if(message != null) {
            player.sendMessage(message);
        }
    }

    protected void overrideActivationMessage() {
        this.overrideActivationMessage = true;
    }

    public void removeOneItem(Player player) {
        if(this.removeOneItem) {
            this.ports.items().removeOneItem(player);
        }
    }

    protected void loadAdditionalData(ConfigurationSection abilitySection) {
    }

    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        return false;
    }

    protected boolean onPlayerItemHit(Player damager, Player target, EntityDamageByEntityEvent event) {
        return false;
    }

    public AbilityType getType() {
        return this.type;
    }

    public String getConfigSection() {
        return this.configSection;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public int getCooldown() {
        return this.cooldown;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public ItemStack getItem() {
        return this.item;
    }

    public boolean isRemoveOneItem() {
        return this.removeOneItem;
    }

    public boolean isProjectileAbility() {
        return this.projectileAbility;
    }

    public List<String> getActivationMessage() {
        return this.activationMessage;
    }
}
