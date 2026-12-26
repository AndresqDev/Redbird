package me.qiooip.lazarus.modules.pvp.api;

import java.util.List;

public interface PvpMessages {

    String text(String path);

    List<String> lines(String path);
}
