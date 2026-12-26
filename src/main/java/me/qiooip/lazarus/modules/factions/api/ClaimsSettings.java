package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.World.Environment;

public interface ClaimsSettings {

    int warzoneRadius(Environment environment);

    boolean claimsMustBeConnected();

    int claimBuffer();

    boolean claimBufferIgnoreRoads();

    double claimPricePerBlock();

    double unclaimPriceMultiplier();

    int minClaimSize();

    int maxClaimSize();

    int mapRadius();
}
