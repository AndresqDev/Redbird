package me.qiooip.lazarus.modules.profiles.storage;

import me.qiooip.lazarus.userdata.settings.Settings;

public final class SettingsCodec {

    public String encode(Settings settings) {
        return String.valueOf(new char[] {
            getBooleanChar(settings.isFoundOre()),
            getBooleanChar(settings.isSounds()),
            getBooleanChar(settings.isMessages()),
            getBooleanChar(settings.isScoreboard()),
            getBooleanChar(settings.isDeathMessages()),
            getBooleanChar(settings.isPublicChat()),
            getBooleanChar(settings.isCobble()),
            getBooleanChar(settings.isLightning())
        });
    }

    public Settings decode(String value) {
        if(value == null || value.isEmpty()) {
            return new Settings();
        }

        return new Settings(
            getBoolean(value.charAt(0)),
            getBoolean(value.charAt(1)),
            getBoolean(value.charAt(2)),
            getBoolean(value.charAt(3)),
            getBoolean(value.charAt(4)),
            getBoolean(value.charAt(5)),
            getBoolean(value.charAt(6)),
            getBoolean(value.charAt(7))
        );
    }

    private static char getBooleanChar(boolean value) {
        return value ? '1' : '0';
    }

    private static boolean getBoolean(char value) {
        return value != '0';
    }
}
