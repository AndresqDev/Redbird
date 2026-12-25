package me.qiooip.lazarus.modules.autosmelt;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltApi;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltDrops;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltExperience;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltItems;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltRandom;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltSotw;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltStatistics;
import me.qiooip.lazarus.modules.autosmelt.bukkit.AutoSmeltService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;

public final class AutoSmeltModule implements Module, AutoSmeltApi {

    private final AutoSmeltService service;

    public AutoSmeltModule(
        AutoSmeltRandom random,
        AutoSmeltItems items,
        AutoSmeltDrops drops,
        AutoSmeltStatistics statistics,
        AutoSmeltExperience experience,
        AutoSmeltSotw sotw,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new AutoSmeltService(random, items, drops, statistics, experience, sotw,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "autosmelt";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public boolean handleAutoSmelt(Player player, Block block, Cancellable event) {
        return this.service.handleAutoSmelt(player, block, event);
    }
}
