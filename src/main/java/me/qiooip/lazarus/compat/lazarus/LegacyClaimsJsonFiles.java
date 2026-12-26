package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.factions.api.ClaimsJsonFiles;
import me.qiooip.lazarus.utils.FileUtils;

import java.io.File;

public final class LegacyClaimsJsonFiles implements ClaimsJsonFiles {

    private final File claimsFile;

    public LegacyClaimsJsonFiles() {
        this(Config.FACTIONS_DIR);
    }

    public LegacyClaimsJsonFiles(File factionsDir) {
        this.claimsFile = FileUtils.getOrCreateFile(factionsDir, "claims.json");
    }

    @Override
    public String readClaims() {
        return FileUtils.readWholeFile(this.claimsFile);
    }

    @Override
    public void writeClaims(String content) {
        FileUtils.writeString(this.claimsFile, content);
    }

    @Override
    public File claimsFile() {
        return this.claimsFile;
    }
}
