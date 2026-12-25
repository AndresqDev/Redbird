package me.qiooip.lazarus.modules.endportal.api;

import org.bukkit.Location;

public interface EndPortalSelection {

    boolean areBothPositionsSet();

    Location positionOne();

    Location positionTwo();
}
