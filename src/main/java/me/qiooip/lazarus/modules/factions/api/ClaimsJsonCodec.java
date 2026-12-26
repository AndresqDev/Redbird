package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.factions.claim.Claim;

import java.util.List;

public interface ClaimsJsonCodec {

    List<Claim> decodeClaims(String content);

    String encodeClaims(List<Claim> claims);
}
