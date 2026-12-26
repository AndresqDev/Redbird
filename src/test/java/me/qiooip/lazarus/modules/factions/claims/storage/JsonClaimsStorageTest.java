package me.qiooip.lazarus.modules.factions.claims.storage;

import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.modules.factions.api.ClaimsJsonCodec;
import me.qiooip.lazarus.modules.factions.api.ClaimsJsonFiles;
import me.qiooip.lazarus.modules.factions.api.ClaimsLoadResult;
import me.qiooip.lazarus.modules.factions.storage.JsonClaimsStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonClaimsStorageTest {

    private FakeFiles files;
    private FakeCodec codec;
    private JsonClaimsStorage storage;

    @BeforeEach
    void setUp() {
        this.files = new FakeFiles();
        this.codec = new FakeCodec();
        this.storage = new JsonClaimsStorage(this.files, this.codec);
    }

    @Test
    void missingContentReturnsEmptyWithoutDecodeOrAnnouncement() {
        ClaimsLoadResult result = this.storage.load();

        assertTrue(result.getClaims().isEmpty());
        assertFalse(result.isAnnounceLoaded());
        assertTrue(result.retainsUnresolved());
        assertEquals(0, this.codec.decodeCalls);
    }

    @Test
    void presentContentDecodesAnnouncesAndRetainsUnresolved() {
        this.files.content = "claims-json";
        Claim claim = new Claim();
        this.codec.decoded = Collections.singletonList(claim);

        ClaimsLoadResult result = this.storage.load();

        assertEquals(Collections.singletonList(claim), result.getClaims());
        assertTrue(result.isAnnounceLoaded());
        assertTrue(result.retainsUnresolved());
        assertSame(this.codec.decoded, result.getClaims());
        assertEquals("claims-json", this.codec.lastDecoded);
    }

    @Test
    void writesEncodeAllListsAndReturnTrue() {
        List<Claim> claims = new ArrayList<>();

        assertTrue(this.storage.write(claims));
        assertSame(claims, this.codec.lastEncoded);
        assertEquals("encoded", this.files.content);
        assertEquals(1, this.files.writeCalls);
    }

    @Test
    void deleteAllAndClaimRemoveHooksAreNoOps() {
        this.storage.deleteAll();
        this.storage.onClaimRemove(null);

        assertEquals(0, this.files.writeCalls);
    }

    private static final class FakeFiles implements ClaimsJsonFiles {

        private String content;
        private int writeCalls;

        @Override
        public String readClaims() {
            return this.content;
        }

        @Override
        public void writeClaims(String content) {
            this.writeCalls++;
            this.content = content;
        }

        @Override
        public File claimsFile() {
            return null;
        }
    }

    private static final class FakeCodec implements ClaimsJsonCodec {

        private List<Claim> decoded = new ArrayList<>();
        private String lastDecoded;
        private List<Claim> lastEncoded;
        private int decodeCalls;

        @Override
        public List<Claim> decodeClaims(String content) {
            this.decodeCalls++;
            this.lastDecoded = content;
            return this.decoded;
        }

        @Override
        public String encodeClaims(List<Claim> claims) {
            this.lastEncoded = claims;
            return "encoded";
        }
    }
}
