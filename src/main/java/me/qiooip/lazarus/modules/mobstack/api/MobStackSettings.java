package me.qiooip.lazarus.modules.mobstack.api;

import java.util.List;

public interface MobStackSettings {

    boolean enabled();

    String colorName();

    int radius();

    List<String> entities();

    int maxAmount();
}
