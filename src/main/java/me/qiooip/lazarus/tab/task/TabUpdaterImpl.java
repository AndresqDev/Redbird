package me.qiooip.lazarus.tab.task;

import me.qiooip.lazarus.compat.lazarus.LegacyDisplayWiring;
import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.tab.TabManager;
import me.qiooip.lazarus.tab.module.TabModule;

public class TabUpdaterImpl implements TabUpdater {

    private final TabUpdater delegate;

    public TabUpdaterImpl(TabManager manager) {
        this.delegate = LegacyDisplayWiring.createTabUpdater(manager);
    }

    @Override
    public void run() {
        this.delegate.run();
    }

    @Override
    public void cancel() {
        this.delegate.cancel();
    }

    @Override
    public void initialSet(PlayerTab tab) {
        this.delegate.initialSet(tab);
    }

    @Override
    public void registerTabModule(TabModule module) {
        this.delegate.registerTabModule(module);
    }
}
