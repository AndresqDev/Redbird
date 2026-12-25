package me.qiooip.lazarus.modules.eotw.api;

import java.util.function.Consumer;

public interface EotwEvents {

    void bind(Consumer<String> onPlayerFactionCreate);

    void unbind();
}
