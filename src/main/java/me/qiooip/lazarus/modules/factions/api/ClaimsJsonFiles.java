package me.qiooip.lazarus.modules.factions.api;

import java.io.File;

public interface ClaimsJsonFiles {

    String readClaims();

    void writeClaims(String content);

    File claimsFile();
}
