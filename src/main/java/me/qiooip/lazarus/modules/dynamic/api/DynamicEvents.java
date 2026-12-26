package me.qiooip.lazarus.modules.dynamic.api;

import java.util.function.Consumer;

public interface DynamicEvents {

    void bindKickListener(Consumer<DynamicKick> listener);

    void unbindKickListener();
}
