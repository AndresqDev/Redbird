package me.qiooip.lazarus.modules.koth.support;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothSigns;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class FakeKothSigns implements KothSigns {

    public ItemStack capSign;
    public ItemStack signItem;
    public final List<Player> capCappers = new ArrayList<>();
    public final List<KothData> capKoths = new ArrayList<>();
    public final List<List<String>> signLines = new ArrayList<>();

    @Override
    public ItemStack createCapSign(Player capper, KothData koth) {
        this.capCappers.add(capper);
        this.capKoths.add(koth);
        return this.capSign;
    }

    @Override
    public ItemStack createSignItem(List<String> lines) {
        this.signLines.add(new ArrayList<>(lines));
        return this.signItem;
    }
}
