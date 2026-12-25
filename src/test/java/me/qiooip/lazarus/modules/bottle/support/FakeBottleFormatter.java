package me.qiooip.lazarus.modules.bottle.support;

import me.qiooip.lazarus.modules.bottle.api.BottleFormatter;

import java.util.ArrayList;
import java.util.List;

public final class FakeBottleFormatter implements BottleFormatter {

    public boolean result = true;
    public final List<String> calls = new ArrayList<>();

    @Override
    public boolean isInteger(String value) {
        this.calls.add(value);
        return this.result;
    }
}
