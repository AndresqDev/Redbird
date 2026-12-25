package me.qiooip.lazarus.modules.stattrak.api;

import java.util.List;

public interface StattrakSettings {

    boolean enabled();

    String killsFormat();

    String killString();

    List<String> trackingItems();
}
