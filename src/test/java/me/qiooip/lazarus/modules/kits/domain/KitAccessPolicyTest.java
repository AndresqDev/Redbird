package me.qiooip.lazarus.modules.kits.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitAccessPolicyTest {

    @ParameterizedTest(name = "{0} op={1} kit={2} wildcard={3} kitmap={4} -> {5}")
    @CsvSource({
        "NORMAL, false, false, false, false, false",
        "NORMAL, false, true, false, false, true",
        "NORMAL, false, false, true, false, true",
        "NORMAL, false, true, true, false, true",
        "NORMAL, true, false, false, false, true",
        "SPECIAL, false, true, true, true, false",
        "SPECIAL, true, false, false, false, true",
        "KITMAP, false, true, true, false, false",
        "KITMAP, false, false, false, true, true",
        "KITMAP, true, false, false, false, true"
    })
    void resolvesAccessFromTypeOperatorAndPermissions(
        KitType type, boolean operator, boolean kitPermission, boolean wildcardPermission,
        boolean kitmapEnabled, boolean expected
    ) {
        KitAccessPolicy policy = new KitAccessPolicy(kitmapEnabled);

        assertTrue(policy.canUse(type, operator, kitPermission, wildcardPermission) == expected);
    }

    @Test
    void operatorCanUseEveryTypeRegardlessOfKitmapOrPermissions() {
        for (boolean kitmapEnabled : new boolean[] {false, true}) {
            KitAccessPolicy policy = new KitAccessPolicy(kitmapEnabled);
            for (KitType type : KitType.values()) {
                assertTrue(policy.canUse(type, true, false, false));
            }
        }
    }

    @Test
    void specialKitsAreNeverAvailableToNonOperators() {
        for (boolean kitmapEnabled : new boolean[] {false, true}) {
            KitAccessPolicy policy = new KitAccessPolicy(kitmapEnabled);
            assertFalse(policy.canUse(KitType.SPECIAL, false, true, true));
        }
    }

    @Test
    void kitmapKitsDependOnlyOnKitmapModeForNonOperators() {
        KitAccessPolicy enabled = new KitAccessPolicy(true);
        KitAccessPolicy disabled = new KitAccessPolicy(false);
        for (boolean kitPermission : new boolean[] {false, true}) {
            for (boolean wildcardPermission : new boolean[] {false, true}) {
                assertTrue(enabled.canUse(KitType.KITMAP, false, kitPermission, wildcardPermission));
                assertFalse(disabled.canUse(KitType.KITMAP, false, kitPermission, wildcardPermission));
            }
        }
    }

    @Test
    void normalKitsRequireEitherPermission() {
        KitAccessPolicy policy = new KitAccessPolicy(false);
        assertFalse(policy.canUse(KitType.NORMAL, false, false, false));
        assertTrue(policy.canUse(KitType.NORMAL, false, true, false));
        assertTrue(policy.canUse(KitType.NORMAL, false, false, true));
        assertTrue(policy.canUse(KitType.NORMAL, false, true, true));
    }

    @Test
    void rejectsNullType() {
        KitAccessPolicy policy = new KitAccessPolicy(false);
        assertThrows(NullPointerException.class, () -> policy.canUse(null, false, false, false));
    }
}
