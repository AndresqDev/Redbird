package me.qiooip.lazarus.modules.conquest.support;

import me.qiooip.lazarus.modules.conquest.api.ConquestSigns;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class FakeConquestSigns implements ConquestSigns {

    public ItemStack capSign;
    public ItemStack signItem;
    public final List<Player> capCappers = new ArrayList<>();
    public final List<String> capFactions = new ArrayList<>();
    public final List<List<String>> signLines = new ArrayList<>();

    @Override
    public ItemStack createCapSign(Player capper, String factionName) {
        this.capCappers.add(capper);
        this.capFactions.add(factionName);
        return this.capSign;
    }

    @Override
    public ItemStack createSignItem(List<String> lines) {
        this.signLines.add(new ArrayList<>(lines));
        return this.signItem;
    }
}
