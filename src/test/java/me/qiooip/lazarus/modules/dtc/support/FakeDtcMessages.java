package me.qiooip.lazarus.modules.dtc.support;

import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeDtcMessages implements DtcMessages {

    public String prefix = "P";
    public List<String> playerUsage = new ArrayList<>(Arrays.asList("PU1", "PU2"));
    public List<String> adminUsage = new ArrayList<>(Arrays.asList("AU1", "AU2"));
    public List<String> infoMessage = new ArrayList<>(Arrays.asList("INFO <location> <amount>"));
    public List<String> startStarted = new ArrayList<>(Arrays.asList("START1 <location> <amount>", "START2 <amount>"));
    public final Map<DtcMessage, String> messages = new EnumMap<>(DtcMessage.class);

    public FakeDtcMessages() {
        this.put(DtcMessage.DESTROYED, "DESTROYED <player> <time>");
        this.put(DtcMessage.HEALTH_MESSAGE, "HEALTH <amount>");
        this.put(DtcMessage.AREA_CREATED, "AREA <player>");
        this.put(DtcMessage.SET_CORE_SET, "CORE <location>");
        this.put(DtcMessage.SET_HEALTH_CHANGED, "CHANGED <health>");
        this.put(DtcMessage.STOP_STOPPED, "STOPPED <player>");
        this.put(DtcMessage.COMMANDS_COMMAND_NOT_FOUND, "COMMANDS_COMMAND_NOT_FOUND <command>");
    }

    public FakeDtcMessages put(DtcMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public List<String> playerUsage() {
        return this.playerUsage;
    }

    @Override
    public List<String> adminUsage() {
        return this.adminUsage;
    }

    @Override
    public List<String> infoMessage() {
        return this.infoMessage;
    }

    @Override
    public List<String> startStarted() {
        return this.startStarted;
    }

    @Override
    public String message(DtcMessage message) {
        return this.messages.getOrDefault(message, message.name());
    }
}
