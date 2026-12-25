package me.qiooip.lazarus.modules.filter.support;

import me.qiooip.lazarus.modules.filter.api.FilterMessage;
import me.qiooip.lazarus.modules.filter.api.FilterMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeFilterMessages implements FilterMessages {

    public String prefix = "P";
    public final Map<FilterMessage, String> messages = new EnumMap<>(FilterMessage.class);
    public List<String> listLines = new ArrayList<>(Arrays.asList("COUNT=<itemcount> ITEMS=<items>"));
    public List<String> usageLines = new ArrayList<>(Arrays.asList("U1", "U2"));

    public FakeFilterMessages() {
        this.put(FilterMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(FilterMessage.COMMANDS_FOR_PLAYERS_ONLY, "PLAYERS_ONLY");
        this.put(FilterMessage.ITEMS_INVALID_NAME, "INVALID");
        this.put(FilterMessage.FILTER_ADDED, "ADDED <item>");
        this.put(FilterMessage.FILTER_REMOVED, "REMOVED <item>");
        this.put(FilterMessage.FILTER_CLEARED, "CLEARED");
        this.put(FilterMessage.FILTER_EMPTY, "EMPTY");
        this.put(FilterMessage.FILTER_TOGGLED_ON, "ON");
        this.put(FilterMessage.FILTER_TOGGLED_OFF, "OFF");
        this.put(FilterMessage.FILTER_ALREADY_FILTERED, "ALREADY");
        this.put(FilterMessage.FILTER_NOT_FILTERED, "NOT_FILTERED");
    }

    public FakeFilterMessages put(FilterMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(FilterMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> listLines() {
        return this.listLines;
    }

    @Override
    public List<String> usageLines() {
        return this.usageLines;
    }
}
