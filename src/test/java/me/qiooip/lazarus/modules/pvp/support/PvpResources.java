package me.qiooip.lazarus.modules.pvp.support;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class PvpResources {

    private PvpResources() {
    }

    public static YamlConfiguration load(String name) {
        try(InputStream stream = PvpResources.class.getClassLoader().getResourceAsStream(name)) {
            if(stream == null) throw new IllegalStateException("missing resource " + name);
            return YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch(Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}
