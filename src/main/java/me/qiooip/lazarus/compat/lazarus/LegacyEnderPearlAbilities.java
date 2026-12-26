package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlAbilities;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlLaunch;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlRefund;
import me.qiooip.lazarus.modules.pvp.api.PvpApi;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class LegacyEnderPearlAbilities implements EnderPearlAbilities {

    @Override
    public EnderPearlLaunch prepareLaunch(Player player, ItemStack itemInHand, int defaultCooldown) {
        PvpApi pvpApi = Lazarus.getInstance().getPvpApi();
        int cooldown = pvpApi.enderPearlCooldown(player, itemInHand, defaultCooldown);
        boolean activateTimer = pvpApi.enderPearlActivatesTimer(itemInHand);
        return new EnderPearlLaunch(cooldown, activateTimer);
    }

    @Override
    public ItemStack refundItem(Player player, EnderPearlRefund refund) {
        switch(refund) {
            case FAKE_PEARL:
                return Lazarus.getInstance().getPvpApi().refundEnderPearlAbility(player, "FAKE_PEARL");
            case FAST_PEARL:
                return Lazarus.getInstance().getPvpApi().refundEnderPearlAbility(player, "FAST_PEARL");
            default:
                return new ItemBuilder(Material.ENDER_PEARL).build();
        }
    }
}
