package me.qiooip.lazarus.modules.pvpprot.api;

import java.util.function.Consumer;

public interface PvpProtEvents {

    void bind(Consumer<PvpProtClaimChange> onChange);

    void unbind();
}
