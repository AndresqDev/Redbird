package me.qiooip.lazarus.modules.filter.api;

import java.util.List;

public interface FilterMessages {

    String prefix();

    String message(FilterMessage message);

    List<String> listLines();

    List<String> usageLines();
}
