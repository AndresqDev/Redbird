package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.abilities.AbilitiesManager;
import me.qiooip.lazarus.abilities.AbilityItem;
import me.qiooip.lazarus.abilities.AbilityType;
import me.qiooip.lazarus.abilities.type.FakePearlAbility;
import me.qiooip.lazarus.abilities.type.FastPearlAbility;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlAbilities;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlLaunch;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlRefund;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class LegacyEnderPearlAbilities implements EnderPearlAbilities {

    @Override
    public EnderPearlLaunch prepareLaunch(Player player, ItemStack itemInHand,
                                          int defaultCooldown) {
        int cooldown = defaultCooldown;
        AbilityItem abilityItem = AbilitiesManager.getInstance().getAbilityItem(itemInHand);

        if(abilityItem instanceof FastPearlAbility) {
            FastPearlAbility fastPearlAbility = (FastPearlAbility) abilityItem;

            if(fastPearlAbility.hasFastPearlMetadata(player)) {
                cooldown = fastPearlAbility.getReducedDuration();
            }

            fastPearlAbility.removeFastPearlMetadata(player);
        }

        boolean activateTimer = !(abilityItem instanceof FakePearlAbility)
            || ((FakePearlAbility) abilityItem).isActivateEnderpearlTimer();

        return new EnderPearlLaunch(cooldown, activateTimer);
    }

    @Override
    public ItemStack refundItem(Player player, EnderPearlRefund refund) {
        switch(refund) {
            case FAKE_PEARL:
                return this.handleAbilityRefund(player, AbilityType.FAKE_PEARL);
            case FAST_PEARL:
                return this.handleAbilityRefund(player, AbilityType.FAST_PEARL);
            default:
                return new ItemBuilder(Material.ENDER_PEARL).build();
        }
    }

    private ItemStack handleAbilityRefund(Player player, AbilityType abilityType) {
        TimerManager timerManager = TimerManager.getInstance();
        timerManager.getGlobalAbilitiesTimer().cancel(player);
        timerManager.getAbilitiesTimer().cancel(player, abilityType);

        return AbilitiesManager.getInstance().getAbilityItemByType(abilityType).getItem();
    }
}
