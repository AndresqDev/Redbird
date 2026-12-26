package me.qiooip.lazarus.modules.display.nms;

import java.lang.reflect.Field;

final class ReflectionFields {

    private ReflectionFields() {
    }

    static Field accessible(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
