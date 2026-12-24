package me.qiooip.lazarus.modules.staff.api;

import java.util.List;

public interface StaffSettings {

    boolean staffModeOnJoinEnabled();

    boolean vanishOnJoinEnabled();

    boolean listShowVanishedStaff();

    String listNoStaffOnline();

    List<StaffItemConfig> staffItems();
}
