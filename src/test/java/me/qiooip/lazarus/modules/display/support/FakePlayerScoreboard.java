package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FakePlayerScoreboard implements PlayerScoreboard {

    public final List<String> calls = new ArrayList<>();
    public final Map<String, String> lines = new LinkedHashMap<>();
    public final List<ChatColor> plainLines = new ArrayList<>();
    public final List<ChatColor> emptyLines = new ArrayList<>();
    public final List<String> conquests = new ArrayList<>();
    public final List<List<Player>> tabRelationCalls = new ArrayList<>();
    public final List<Boolean> lunarOnlyCalls = new ArrayList<>();
    public boolean unregistered;
    public boolean update;
    public boolean isEmpty = true;
    public RuntimeException failOnClear;

    @Override
    public void unregister() {
        this.unregistered = true;
        this.calls.add("unregister");
    }

    @Override
    public void clear() {
        this.isEmpty = true;
        this.calls.add("clear");
        if(this.failOnClear != null) {
            throw this.failOnClear;
        }
    }

    @Override
    public void update() {
        this.update = true;
        this.calls.add("update");
    }

    @Override
    public void add(String value, String time) {
        this.isEmpty = false;
        this.lines.put(value, time);
        this.calls.add("add:" + value + "=" + time);
    }

    @Override
    public void addLine(ChatColor color) {
        this.isEmpty = false;
        this.plainLines.add(color);
        this.calls.add("line:" + color.name());
    }

    @Override
    public void addEmptyLine(ChatColor color) {
        this.isEmpty = false;
        this.emptyLines.add(color);
        this.calls.add("empty:" + color.name());
    }

    @Override
    public void addConquest(String prefix, String value, String suffix) {
        this.isEmpty = false;
        this.conquests.add(prefix + "|" + value + "|" + suffix);
        this.calls.add("conquest:" + prefix + "|" + value + "|" + suffix);
    }

    @Override
    public void addLinesAndFooter() {
        this.isEmpty = false;
        this.calls.add("footer");
    }

    @Override
    public boolean isEmpty() {
        return this.isEmpty;
    }

    @Override
    public void setUpdate(boolean value) {
        this.update = value;
        this.calls.add("setUpdate:" + value);
    }

    @Override
    public void updateTabRelations(Iterable<? extends Player> players, boolean lunarOnly) {
        List<Player> list = new ArrayList<>();

        for(Player player : players) {
            list.add(player);
        }

        this.tabRelationCalls.add(list);
        this.lunarOnlyCalls.add(lunarOnly);
        this.calls.add("tabRelations:" + list.size() + ":" + lunarOnly);
    }

    @Override
    public void updateRelation(Player player) {
        this.calls.add("updateRelation:" + player.getName());
        List<Player> list = new ArrayList<>();
        list.add(player);
        this.tabRelationCalls.add(list);
        this.lunarOnlyCalls.add(false);
    }
}
