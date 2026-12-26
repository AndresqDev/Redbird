package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsPlugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class LegacyTopCommandsPluginTest {

    @Test
    void readsVersionAndTranslatesColors() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            Field descriptionField = null;
            for(Field candidate : JavaPlugin.class.getDeclaredFields()) {
                if(candidate.getType() == PluginDescriptionFile.class) {
                    descriptionField = candidate;
                    break;
                }
            }
            descriptionField.setAccessible(true);
            descriptionField.set(lazarus,
                new PluginDescriptionFile("Lazarus", "1.4.6", "me.qiooip.lazarus.Lazarus"));
            field.set(null, lazarus);

            LegacyTopCommandsPlugin plugin = new LegacyTopCommandsPlugin();
            assertEquals("1.4.6", plugin.version());
            assertEquals("§aHello §cWorld", plugin.color("&aHello &cWorld"));
            assertEquals("plain", plugin.color("plain"));
        } finally {
            field.set(null, old);
        }
    }
}
