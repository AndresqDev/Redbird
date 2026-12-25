package me.qiooip.lazarus.modules.eotw.support;

import me.qiooip.lazarus.modules.eotw.api.EotwKoth;
import me.qiooip.lazarus.modules.eotw.api.EotwKoths;

import java.util.ArrayList;
import java.util.List;

public final class FakeEotwKoths implements EotwKoths {

    public boolean kothPresent = true;
    public final List<String> findCalls = new ArrayList<>();
    public final List<String> startCalls = new ArrayList<>();
    public final List<String> stopRunningCalls = new ArrayList<>();
    public final EotwKoth koth = () -> this.startCalls.add("EOTW");

    @Override
    public EotwKoth findKoth(String name) {
        this.findCalls.add(name);
        return this.kothPresent ? this.koth : null;
    }

    @Override
    public void stopRunningKoth(String name) {
        this.stopRunningCalls.add(name);
    }
}
