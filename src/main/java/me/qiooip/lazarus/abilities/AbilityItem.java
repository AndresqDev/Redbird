package me.qiooip.lazarus.abilities;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class AbilityItem {

    private final me.qiooip.lazarus.modules.pvp.abilities.AbilityItem delegate;

    public AbilityItem(me.qiooip.lazarus.modules.pvp.abilities.AbilityItem delegate) {
        this.delegate = delegate;
        AbilityType legacy = AbilityType.valueOf(delegate.getType().name());
        legacy.setDisplayName(delegate.getType().getDisplayName());
    }

    public AbilityType getType() { return AbilityType.valueOf(this.delegate.getType().name()); }
    public String getConfigSection() { return this.delegate.getConfigSection(); }
    public String getDisplayName() { return this.delegate.getDisplayName(); }
    public int getCooldown() { return this.delegate.getCooldown(); }
    public boolean isEnabled() { return this.delegate.isEnabled(); }
    public ItemStack getItem() { return this.delegate.getItem(); }
    public boolean isRemoveOneItem() { return this.delegate.isRemoveOneItem(); }
    public boolean isProjectileAbility() { return this.delegate.isProjectileAbility(); }
    public List<String> getActivationMessage() { return this.delegate.getActivationMessage(); }
    public void sendActivationMessage(Player player) { this.delegate.sendActivationMessage(player); }
    public void removeOneItem(Player player) { this.delegate.removeOneItem(player); }
    public void handleAbilityRefund(Player player, String message) {
        this.delegate.handleAbilityRefund(player, message);
    }
    public me.qiooip.lazarus.modules.pvp.abilities.AbilityItem delegate() { return this.delegate; }
}
