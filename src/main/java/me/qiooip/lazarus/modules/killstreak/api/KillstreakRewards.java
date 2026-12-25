package me.qiooip.lazarus.modules.killstreak.api;

import java.util.List;
import java.util.Map;

public interface KillstreakRewards {

    Map<Integer, List<String>> load();
}
