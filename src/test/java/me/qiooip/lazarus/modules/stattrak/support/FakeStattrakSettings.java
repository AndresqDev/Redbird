package me.qiooip.lazarus.modules.stattrak.support;

import me.qiooip.lazarus.modules.stattrak.api.StattrakSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeStattrakSettings implements StattrakSettings {

    public boolean enabled = true;
    public String killsFormat = "§6§lKills§7: §b<kills>";
    public String killString = "§e<player> §fwas slain by §e<killer> §6<date>";
    public List<String> trackingItems = new ArrayList<>(Arrays.asList("DIAMOND_SWORD", "IRON_SWORD"));

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public String killsFormat() {
        return this.killsFormat;
    }

    @Override
    public String killString() {
        return this.killString;
    }

    @Override
    public List<String> trackingItems() {
        return this.trackingItems;
    }
}
