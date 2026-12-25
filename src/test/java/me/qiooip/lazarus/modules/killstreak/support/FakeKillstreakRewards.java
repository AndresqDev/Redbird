package me.qiooip.lazarus.modules.killstreak.support;

import me.qiooip.lazarus.modules.killstreak.api.KillstreakRewards;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeKillstreakRewards implements KillstreakRewards {

    public final Map<Integer, List<String>> rewards = new HashMap<>();
    public int calls;
    public RuntimeException failure;

    @Override
    public Map<Integer, List<String>> load() {
        this.calls++;
        if(this.failure != null) {
            throw this.failure;
        }
        return new HashMap<>(this.rewards);
    }
}
