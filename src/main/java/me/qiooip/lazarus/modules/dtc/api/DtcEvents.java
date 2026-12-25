package me.qiooip.lazarus.modules.dtc.api;

import me.qiooip.lazarus.games.dtc.DtcData;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

public interface DtcEvents {

    void fireStart(DtcData data);

    void fireStop(DtcData data);

    void fireDestroyed(DtcData data, Player winner);

    void bindDestroyedListener(Consumer<Player> listener);

    void unbindDestroyedListener();
}
