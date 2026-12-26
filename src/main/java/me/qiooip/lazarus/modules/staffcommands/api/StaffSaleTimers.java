package me.qiooip.lazarus.modules.staffcommands.api;

public interface StaffSaleTimers {

    boolean isActive(String name);

    void activate(String name, int duration);

    String timeLeft(String name);

    void cancel(String name);
}
