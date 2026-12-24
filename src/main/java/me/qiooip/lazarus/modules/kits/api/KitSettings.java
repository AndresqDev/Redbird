package me.qiooip.lazarus.modules.kits.api;

import java.util.List;
import java.util.Map;

public interface KitSettings {

    boolean kitmapModeEnabled();

    boolean firstJoinKitEnabled();

    String firstJoinKit();

    List<String> kitSignFormat();

    Map<String, List<String>> kitSignFormatOverrides();
}
