package me.qiooip.lazarus.modules.pvp.support;

import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class PvpTestPotionTypes {

    private static final String[] NAMES = {
        "SPEED", "SLOW", "FAST_DIGGING", "SLOW_DIGGING", "INCREASE_DAMAGE", "HEAL", "HARM",
        "JUMP", "CONFUSION", "REGENERATION", "DAMAGE_RESISTANCE", "FIRE_RESISTANCE",
        "WATER_BREATHING", "INVISIBILITY", "BLINDNESS", "NIGHT_VISION", "HUNGER", "WEAKNESS",
        "POISON", "WITHER", "HEALTH_BOOST", "ABSORPTION", "SATURATION"
    };

    private PvpTestPotionTypes() {
    }

    @SuppressWarnings("unchecked")
    public static void install() {
        try {
            Field byNameField = PotionEffectType.class.getDeclaredField("byName");
            byNameField.setAccessible(true);
            Map<String, PotionEffectType> byName = (Map<String, PotionEffectType>) byNameField.get(null);
            if(byName == null) {
                byName = new HashMap<>();
                byNameField.set(null, byName);
            }

            Field byIdField = PotionEffectType.class.getDeclaredField("byId");
            byIdField.setAccessible(true);
            PotionEffectType[] byId = (PotionEffectType[]) byIdField.get(null);

            for(int index = 0; index < NAMES.length; index++) {
                String name = NAMES[index];
                int id = index + 1;
                PotionEffectType type = byName.get(name.toLowerCase());
                if(type == null) {
                    type = mock(PotionEffectType.class);
                    when(type.getId()).thenReturn(id);
                    when(type.getName()).thenReturn(name);
                    byName.put(name.toLowerCase(), type);
                } else if(!byName.containsKey(name.toLowerCase())) {
                    byName.put(name.toLowerCase(), type);
                }
                if(byId != null && id < byId.length && byId[id] == null) {
                    byId[id] = type;
                }
            }
        } catch(ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
