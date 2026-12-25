package me.qiooip.lazarus.modules.inventory.support;

import me.qiooip.lazarus.modules.inventory.api.InventoryStatistics;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeInventoryStatistics implements InventoryStatistics {

    public final List<Call> calls = new ArrayList<>();

    @Override
    public void increaseMineBlock(Player player, Material material) {
        this.calls.add(new Call(player, material));
    }

    public static final class Call {

        public final Player player;
        public final Material material;

        private Call(Player player, Material material) {
            this.player = player;
            this.material = material;
        }
    }
}
