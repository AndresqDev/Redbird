package me.qiooip.lazarus.modules.freeze.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFreezeEffects;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LegacyFreezeEffectsTest {

    @Test
    void serverEffectDelegatesToNmsUtils() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            NmsUtils nms = mock(NmsUtils.class);
            field.set(null, nms);
            Player player = mock(Player.class);
            PotionEffect effect = new PotionEffect(PotionEffectType.JUMP, Integer.MAX_VALUE, 128);

            new LegacyFreezeEffects().addServerEffect(player, effect);

            verify(nms).addPotionEffect(player, effect);
        } finally {
            field.set(null, old);
        }
    }
}
