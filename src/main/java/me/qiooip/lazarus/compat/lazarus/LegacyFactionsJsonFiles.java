package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.factions.api.FactionsJsonFiles;
import me.qiooip.lazarus.utils.FileUtils;

import java.io.File;

public final class LegacyFactionsJsonFiles implements FactionsJsonFiles {

    private final File factionsFile;
    private final File playersFile;

    public LegacyFactionsJsonFiles() {
        this(Config.FACTIONS_DIR);
    }

    public LegacyFactionsJsonFiles(File factionsDir) {
        this.factionsFile = FileUtils.getOrCreateFile(factionsDir, "factions.json");
        this.playersFile = FileUtils.getOrCreateFile(factionsDir, "players.json");
    }

    @Override
    public String readFactions() {
        return FileUtils.readWholeFile(this.factionsFile);
    }

    @Override
    public void writeFactions(String content) {
        FileUtils.writeString(this.factionsFile, content);
    }

    @Override
    public String readPlayers() {
        return FileUtils.readWholeFile(this.playersFile);
    }

    @Override
    public void writePlayers(String content) {
        FileUtils.writeString(this.playersFile, content);
    }

    @Override
    public void deletePlayers() {
        this.playersFile.delete();
    }
}
