package me.qiooip.lazarus.modules.reboot.api;

public interface RebootApi {

    boolean isRebooting();

    void startReboot(int time);

    void cancelReboot();

    String getScoreboardEntry();
}
