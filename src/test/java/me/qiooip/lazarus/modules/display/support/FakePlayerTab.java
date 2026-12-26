package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.tab.PlayerTab;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FakePlayerTab implements PlayerTab {

    public final Player player;
    public final Map<Integer, String> lines = new LinkedHashMap<>();
    public final List<String> calls = new ArrayList<>();
    public boolean unregistered;

    public FakePlayerTab(Player player) {
        this.player = player;
    }

    @Override
    public Player getPlayer() {
        return this.player;
    }

    @Override
    public void unregister() {
        this.unregistered = true;
        this.calls.add("unregister");
    }

    @Override
    public void set(int index, String line) {
        this.lines.put(index, line);
        this.calls.add(index + "=" + line);
    }
}
