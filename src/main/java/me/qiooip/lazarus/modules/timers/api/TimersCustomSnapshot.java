package me.qiooip.lazarus.modules.timers.api;

public final class TimersCustomSnapshot {

    private final String name;
    private final String placeholder;
    private final String dynamicTimeLeft;

    public TimersCustomSnapshot(String name, String placeholder, String dynamicTimeLeft) {
        this.name = name;
        this.placeholder = placeholder;
        this.dynamicTimeLeft = dynamicTimeLeft;
    }

    public String name() {
        return this.name;
    }

    public String placeholder() {
        return this.placeholder;
    }

    public String dynamicTimeLeft() {
        return this.dynamicTimeLeft;
    }
}
