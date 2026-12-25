package me.qiooip.lazarus.modules.enderpearl.support;

import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlAbilities;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlLaunch;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlRefund;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeEnderPearlAbilities implements EnderPearlAbilities {

    public EnderPearlLaunch launch = new EnderPearlLaunch(20, true);
    public int defaultCooldown = -1;
    public int prepareCalls;
    public final Map<EnderPearlRefund, ItemStack> refundItems =
        new EnumMap<>(EnderPearlRefund.class);
    public final List<EnderPearlRefund> refundRequests = new ArrayList<>();

    @Override
    public EnderPearlLaunch prepareLaunch(Player player, ItemStack itemInHand,
                                          int defaultCooldown) {
        this.prepareCalls++;
        this.defaultCooldown = defaultCooldown;
        return this.launch;
    }

    @Override
    public ItemStack refundItem(Player player, EnderPearlRefund refund) {
        this.refundRequests.add(refund);
        return this.refundItems.get(refund);
    }
}
