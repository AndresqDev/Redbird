package me.qiooip.lazarus.compat.lazarus;

import com.lunarclient.bukkitapi.LunarClientAPI;
import me.qiooip.lazarus.modules.display.api.DisplayLunar;
import org.bukkit.entity.Player;

import java.util.List;

public final class LegacyDisplayLunar implements DisplayLunar {

    @Override
    public void overrideNametag(Player target, List<String> nametag, Player viewer) {
        LunarClientAPI.getInstance().overrideNametag(target, nametag, viewer);
    }
}
