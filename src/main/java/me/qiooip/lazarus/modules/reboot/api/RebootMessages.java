package me.qiooip.lazarus.modules.reboot.api;

import java.util.List;

public interface RebootMessages {

    String prefix();

    String message(RebootMessage message);

    List<String> usage();

    List<String> broadcast();

    List<String> canceled();

    String kickMessage();
}
