package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsPlugin;

import java.util.ArrayList;
import java.util.List;

public final class FakeTopCommandsPlugin implements TopCommandsPlugin {

    public final List<String> coloredInputs = new ArrayList<>();
    public String version = "1.4.6";
    public int versionCalls;
    public int reloadCalls;
    public Runnable onReload = () -> {
    };

    @Override
    public String version() {
        this.versionCalls++;
        return this.version;
    }

    @Override
    public String color(String message) {
        this.coloredInputs.add(message);
        return "C(" + message + ")";
    }

    @Override
    public void reloadConfigs() {
        this.reloadCalls++;
        this.onReload.run();
    }
}
