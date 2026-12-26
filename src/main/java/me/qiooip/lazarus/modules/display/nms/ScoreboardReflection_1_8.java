package me.qiooip.lazarus.modules.display.nms;

import net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardScore;
import net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardScore.EnumScoreboardAction;
import net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardTeam;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

public class ScoreboardReflection_1_8 {

    public static class PacketPlayOutScoreboardTeamWrapper {

        private static final MethodHandle NAME_SETTER;
        private static final MethodHandle DISPLAY_NAME_SETTER;
        private static final MethodHandle PREFIX_SETTER;
        private static final MethodHandle SUFFIX_SETTER;
        private static final MethodHandle ACTION_SETTER;

        static {
            MethodHandle NAME_SETTERLocal = null;
            MethodHandle DISPLAY_NAME_SETTERLocal = null;
            MethodHandle PREFIX_SETTERLocal = null;
            MethodHandle SUFFIX_SETTERLocal = null;
            MethodHandle ACTION_SETTERLocal = null;

            try {
                MethodHandles.Lookup lookup = MethodHandles.lookup();

                NAME_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutScoreboardTeam.class, "a"));
                DISPLAY_NAME_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutScoreboardTeam.class, "b"));
                PREFIX_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutScoreboardTeam.class, "c"));
                SUFFIX_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutScoreboardTeam.class, "d"));
                ACTION_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutScoreboardTeam.class, "h"));
            } catch(Throwable t) {
                t.printStackTrace();
            }
            NAME_SETTER = NAME_SETTERLocal;
            DISPLAY_NAME_SETTER = DISPLAY_NAME_SETTERLocal;
            PREFIX_SETTER = PREFIX_SETTERLocal;
            SUFFIX_SETTER = SUFFIX_SETTERLocal;
            ACTION_SETTER = ACTION_SETTERLocal;
        }

        public static PacketPlayOutScoreboardTeam updateTeam(String name, String prefix, String suffix) {
            PacketPlayOutScoreboardTeam packet = new PacketPlayOutScoreboardTeam();

            try {
                NAME_SETTER.invokeExact(packet, name);
                DISPLAY_NAME_SETTER.invokeExact(packet, name);
                PREFIX_SETTER.invokeExact(packet, prefix);
                SUFFIX_SETTER.invokeExact(packet, suffix);
                ACTION_SETTER.invokeExact(packet, 2);
            } catch(Throwable t) {
                t.printStackTrace();
            }

            return packet;
        }
    }

    public static class PacketPlayOutScoreboardScoreWrapper {

        private static final MethodHandle ENTRY_SETTER;
        private static final MethodHandle OBJECTIVE_SETTER;
        private static final MethodHandle VALUE_SETTER;
        private static final MethodHandle ACTION_SETTER;

        static {
            MethodHandle ENTRY_SETTERLocal = null;
            MethodHandle OBJECTIVE_SETTERLocal = null;
            MethodHandle VALUE_SETTERLocal = null;
            MethodHandle ACTION_SETTERLocal = null;

            try {
                MethodHandles.Lookup lookup = MethodHandles.lookup();

                ENTRY_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutScoreboardScore.class, "a"));
                OBJECTIVE_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutScoreboardScore.class, "b"));
                VALUE_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutScoreboardScore.class, "c"));
                ACTION_SETTERLocal = lookup.unreflectSetter(ReflectionFields.accessible(PacketPlayOutScoreboardScore.class, "d"));
            } catch(Throwable t) {
                t.printStackTrace();
            }
            ENTRY_SETTER = ENTRY_SETTERLocal;
            OBJECTIVE_SETTER = OBJECTIVE_SETTERLocal;
            VALUE_SETTER = VALUE_SETTERLocal;
            ACTION_SETTER = ACTION_SETTERLocal;
        }

        public static PacketPlayOutScoreboardScore createNewScore(String entry, int value) {
            PacketPlayOutScoreboardScore packet = new PacketPlayOutScoreboardScore();

            try {
                ENTRY_SETTER.invokeExact(packet, entry);
                OBJECTIVE_SETTER.invokeExact(packet, "lazarus");
                VALUE_SETTER.invokeExact(packet, value);
                ACTION_SETTER.invokeExact(packet, EnumScoreboardAction.CHANGE);
            } catch(Throwable t) {
                t.printStackTrace();
            }

            return packet;
        }
    }
}
