package me.qiooip.lazarus.modules.mountain.api;

import java.util.List;

public interface MountainMessages {

    String prefix();

    List<String> adminUsage();

    String commandHeader();

    String commandFooter();

    String listTitle();

    String listAdminFormat();

    String listPlayerFormat();

    List<String> respawned();

    String message(MountainMessage message);
}
