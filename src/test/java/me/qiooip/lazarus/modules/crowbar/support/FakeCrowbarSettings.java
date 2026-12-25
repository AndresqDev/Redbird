package me.qiooip.lazarus.modules.crowbar.support;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarSettings;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class FakeCrowbarSettings implements CrowbarSettings {

    public ItemStack item = mock(ItemStack.class);
    public String name = "§3§lCrowbar";
    public List<String> lore = new ArrayList<>(Arrays.asList(
        "§5Spawners: §a{§c<scount>§a}", "§5Portals: §a{§c<pcount>§a}"));
    public int spawnerUses = 1;
    public int portalUses = 6;
    public String spawnerNameColor = "§a§l";
    public boolean disableInWarzone;

    public FakeCrowbarSettings() {
        when(this.item.getType()).thenReturn(Material.GOLD_HOE);
    }

    @Override
    public ItemStack item() {
        return this.item;
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public List<String> lore() {
        return this.lore;
    }

    @Override
    public int spawnerUses() {
        return this.spawnerUses;
    }

    @Override
    public int portalUses() {
        return this.portalUses;
    }

    @Override
    public String spawnerNameColor() {
        return this.spawnerNameColor;
    }

    @Override
    public boolean disableInWarzone() {
        return this.disableInWarzone;
    }
}
