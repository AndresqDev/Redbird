package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;

import java.io.File;
import java.util.List;

public interface ClaimsStorage {

    ClaimsLoadResult load();

    boolean write(List<Claim> claims);

    default File claimsFile() {
        return null;
    }

    void deleteAll();

    void onClaimRemove(FactionClaimChangeEvent event);
}
