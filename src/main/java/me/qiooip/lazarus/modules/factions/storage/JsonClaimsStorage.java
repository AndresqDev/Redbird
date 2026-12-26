package me.qiooip.lazarus.modules.factions.storage;

import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.modules.factions.api.ClaimsJsonCodec;
import me.qiooip.lazarus.modules.factions.api.ClaimsJsonFiles;
import me.qiooip.lazarus.modules.factions.api.ClaimsLoadResult;
import me.qiooip.lazarus.modules.factions.api.ClaimsStorage;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class JsonClaimsStorage implements ClaimsStorage {

    private final ClaimsJsonFiles files;
    private final ClaimsJsonCodec codec;

    public JsonClaimsStorage(ClaimsJsonFiles files, ClaimsJsonCodec codec) {
        this.files = Objects.requireNonNull(files, "files");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    @Override
    public ClaimsLoadResult load() {
        String content = this.files.readClaims();
        if(content == null) {
            return new ClaimsLoadResult(Collections.emptyList(), false, true);
        }
        return new ClaimsLoadResult(this.codec.decodeClaims(content), true, true);
    }

    @Override
    public boolean write(List<Claim> claims) {
        this.files.writeClaims(this.codec.encodeClaims(claims));
        return true;
    }

    @Override
    public File claimsFile() {
        return this.files.claimsFile();
    }

    @Override
    public void deleteAll() {
    }

    @Override
    public void onClaimRemove(FactionClaimChangeEvent event) {
    }
}
