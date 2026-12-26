package me.qiooip.lazarus.modules.display.nms;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.server.v1_8_R3.ChatComponentText;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction;
import net.minecraft.server.v1_8_R3.WorldSettings.EnumGamemode;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.Collections;

public class TabReflection_1_8 {

    public static final Property BLANK_SKIN = new Property("textures", DisplaySkins.VALUE, DisplaySkins.SIGNATURE);

    public static class PacketPlayOutPlayerInfoWrapper {

        private static final MethodHandle PLAYER_INFO_SETTER;
        private static final MethodHandle ACTION_SETTER;

        static {
            MethodHandle PLAYER_INFO_SETTERLocal = null;
            MethodHandle ACTION_SETTERLocal = null;

            try {
                MethodHandles.Lookup lookup = MethodHandles.lookup();

                PLAYER_INFO_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutPlayerInfo.class, "b"));
                ACTION_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutPlayerInfo.class, "a"));
            } catch(Throwable t) {
                t.printStackTrace();
            }
            PLAYER_INFO_SETTER = PLAYER_INFO_SETTERLocal;
            ACTION_SETTER = ACTION_SETTERLocal;
        }

        public static PacketPlayOutPlayerInfo newAddPacket(GameProfile gameProfile) {
            PacketPlayOutPlayerInfo packet = new PacketPlayOutPlayerInfo();

            try {
                PacketPlayOutPlayerInfo.PlayerInfoData infoData = packet.new PlayerInfoData(gameProfile, 0,
                    EnumGamemode.NOT_SET, new ChatComponentText(gameProfile.getName()));

                PLAYER_INFO_SETTER.invokeExact(packet, Collections.singletonList(infoData));
                ACTION_SETTER.invokeExact(packet, EnumPlayerInfoAction.ADD_PLAYER);
            } catch(Throwable t) {
                t.printStackTrace();
            }

            return packet;
        }

        public static PacketPlayOutPlayerInfo newRemovePacket(GameProfile gameProfile) {
            PacketPlayOutPlayerInfo packet = new PacketPlayOutPlayerInfo();

            try {
                PacketPlayOutPlayerInfo.PlayerInfoData infoData = packet.new PlayerInfoData(gameProfile, 0,
                    EnumGamemode.NOT_SET, new ChatComponentText(gameProfile.getName()));

                PLAYER_INFO_SETTER.invokeExact(packet, Collections.singletonList(infoData));
                ACTION_SETTER.invokeExact(packet, EnumPlayerInfoAction.REMOVE_PLAYER);
            } catch(Throwable t) {
                t.printStackTrace();
            }

            return packet;
        }

        public static PacketPlayOutPlayerInfo updateDisplayName(GameProfile profile, String displayName) {
            PacketPlayOutPlayerInfo packet = new PacketPlayOutPlayerInfo();

            try {
                PacketPlayOutPlayerInfo.PlayerInfoData infoData = packet.new PlayerInfoData(profile, 0,
                    EnumGamemode.NOT_SET, new ChatComponentText(displayName));

                PLAYER_INFO_SETTER.invokeExact(packet, Collections.singletonList(infoData));
                ACTION_SETTER.invokeExact(packet, EnumPlayerInfoAction.UPDATE_DISPLAY_NAME);
            } catch(Throwable t) {
                t.printStackTrace();
            }

            return packet;
        }
    }
}
