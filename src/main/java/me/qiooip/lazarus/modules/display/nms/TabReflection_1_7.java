package me.qiooip.lazarus.modules.display.nms;

import net.minecraft.server.v1_7_R4.PacketPlayOutPlayerInfo;
import net.minecraft.util.com.mojang.authlib.GameProfile;
import net.minecraft.util.com.mojang.authlib.properties.Property;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

public class TabReflection_1_7 {

    public static final Property BLANK_SKIN = new Property("textures", DisplaySkins.VALUE, DisplaySkins.SIGNATURE);

    public static class PacketPlayOutPlayerInfoWrapper {

        private static final MethodHandle PLAYER_SETTER;
        private static final MethodHandle USERNAME_SETTER;
        private static final MethodHandle ACTION_SETTER;

        static {
            MethodHandle PLAYER_SETTERLocal = null;
            MethodHandle USERNAME_SETTERLocal = null;
            MethodHandle ACTION_SETTERLocal = null;

            try {
                MethodHandles.Lookup lookup = MethodHandles.lookup();

                PLAYER_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutPlayerInfo.class, "player"));
                USERNAME_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutPlayerInfo.class, "username"));
                ACTION_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutPlayerInfo.class, "action"));
            } catch(Throwable t) {
                t.printStackTrace();
            }
            PLAYER_SETTER = PLAYER_SETTERLocal;
            USERNAME_SETTER = USERNAME_SETTERLocal;
            ACTION_SETTER = ACTION_SETTERLocal;
        }

        public static PacketPlayOutPlayerInfo newAddPacket(GameProfile gameProfile) {
            PacketPlayOutPlayerInfo packet = new PacketPlayOutPlayerInfo();

            try {
                PLAYER_SETTER.invokeExact(packet, gameProfile);
                USERNAME_SETTER.invokeExact(packet, gameProfile.getName());
                ACTION_SETTER.invokeExact(packet, 0);
            } catch(Throwable t) {
                t.printStackTrace();
            }

            return packet;
        }

        public static PacketPlayOutPlayerInfo newRemovePacket(GameProfile gameProfile) {
            PacketPlayOutPlayerInfo packet = new PacketPlayOutPlayerInfo();

            try {
                PLAYER_SETTER.invokeExact(packet, gameProfile);
                USERNAME_SETTER.invokeExact(packet, gameProfile.getName());
                ACTION_SETTER.invokeExact(packet, 4);
            } catch(Throwable t) {
                t.printStackTrace();
            }

            return packet;
        }
    }
}
