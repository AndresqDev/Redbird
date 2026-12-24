package me.qiooip.lazarus.modules.staff.api;

import java.util.List;

public interface StaffMessages {

    String prefix();

    String message(StaffMessage message);

    List<String> listCommand();
}
