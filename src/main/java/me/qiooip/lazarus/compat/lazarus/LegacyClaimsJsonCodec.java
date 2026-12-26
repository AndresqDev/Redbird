package me.qiooip.lazarus.compat.lazarus;

import com.google.gson.Gson;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.modules.factions.api.ClaimsJsonCodec;
import me.qiooip.lazarus.utils.GsonUtils;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class LegacyClaimsJsonCodec implements ClaimsJsonCodec {

    private final Supplier<Gson> gson;

    public LegacyClaimsJsonCodec() {
        this(() -> Lazarus.getInstance().getGson());
    }

    public LegacyClaimsJsonCodec(Supplier<Gson> gson) {
        this.gson = Objects.requireNonNull(gson, "gson");
    }

    @Override
    public List<Claim> decodeClaims(String content) {
        return this.gson.get().fromJson(content, GsonUtils.CLAIM_TYPE);
    }

    @Override
    public String encodeClaims(List<Claim> claims) {
        return this.gson.get().toJson(claims, GsonUtils.CLAIM_TYPE);
    }
}
