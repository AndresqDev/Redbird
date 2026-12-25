package me.qiooip.lazarus.modules.eotw.api;

public interface EotwKoths {

    EotwKoth findKoth(String name);

    void stopRunningKoth(String name);
}
