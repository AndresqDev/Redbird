package me.qiooip.lazarus.modules.lunarclient.api;

public interface LunarEvents {

    void bindClient(LunarClientEvents events);

    void bindWaypoints(LunarWaypoints waypoints);
}
