package me.qiooip.lazarus.modules.timers.api;

import java.util.UUID;

public interface TimersFaction {

    UUID id();

    double dtr();

    double maxDtr();

    boolean frozen();

    void setDtr(double dtr);

    void clearRallyLocation();

    void sendMessage(String message);
}
