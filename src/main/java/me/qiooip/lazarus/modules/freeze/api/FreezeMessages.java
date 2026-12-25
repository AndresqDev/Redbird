package me.qiooip.lazarus.modules.freeze.api;

import java.util.List;

public interface FreezeMessages {

    String prefix();

    String message(FreezeMessage message);

    List<String> frozenMessageLines();
}
