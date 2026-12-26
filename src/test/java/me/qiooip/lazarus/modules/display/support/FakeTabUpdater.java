package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.tab.module.TabModule;
import me.qiooip.lazarus.tab.task.TabUpdater;

import java.util.ArrayList;
import java.util.List;

public final class FakeTabUpdater implements TabUpdater {

    public boolean cancelled;
    public boolean ran;
    public final List<PlayerTab> initialSets = new ArrayList<>();
    public final List<TabModule> modules = new ArrayList<>();

    @Override
    public void run() {
        this.ran = true;
    }

    @Override
    public void cancel() {
        this.cancelled = true;
    }

    @Override
    public void initialSet(PlayerTab tab) {
        this.initialSets.add(tab);
    }

    @Override
    public void registerTabModule(TabModule module) {
        this.modules.add(module);
    }
}
