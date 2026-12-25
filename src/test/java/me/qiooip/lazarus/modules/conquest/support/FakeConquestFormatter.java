package me.qiooip.lazarus.modules.conquest.support;

import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.modules.conquest.api.ConquestFormatter;

import java.util.ArrayList;
import java.util.List;

public final class FakeConquestFormatter implements ConquestFormatter {

    public final List<ConquestData> formattedData = new ArrayList<>();
    public final List<String> formattedMessages = new ArrayList<>();

    @Override
    public String formatConquest(ConquestData conquest, String message) {
        this.formattedData.add(conquest);
        this.formattedMessages.add(message);
        return "F:" + message;
    }

    @Override
    public boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch(NumberFormatException error) {
            return false;
        }
    }
}
