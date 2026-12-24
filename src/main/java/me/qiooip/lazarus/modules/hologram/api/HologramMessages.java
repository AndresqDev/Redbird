package me.qiooip.lazarus.modules.hologram.api;

import java.util.List;

public interface HologramMessages {

    String prefix();

    List<String> adminUsage();

    List<String> playerUsage();

    String message(HologramMessage message);
}
