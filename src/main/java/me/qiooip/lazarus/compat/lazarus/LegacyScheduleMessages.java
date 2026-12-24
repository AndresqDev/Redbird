package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessage;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;
import me.qiooip.lazarus.utils.Messages;

import java.util.List;

public final class LegacyScheduleMessages implements ScheduleMessages {

    @Override
    public String prefix() {
        return Language.SCHEDULE_PREFIX;
    }

    @Override
    public List<String> adminUsage() {
        return Language.SCHEDULE_COMMAND_USAGE_ADMIN;
    }

    @Override
    public String message(ScheduleMessage message) {
        switch(message) {
            case COMMAND_HEADER: return Language.SCHEDULE_COMMAND_HEADER;
            case COMMAND_FOOTER: return Language.SCHEDULE_COMMAND_FOOTER;
            case UPCOMING_EVENTS_FORMAT: return Language.SCHEDULE_UPCOMING_EVENTS_FORMAT;
            case CLEAR_NO_SCHEDULES: return Language.SCHEDULE_CLEAR_NO_SCHEDULES;
            case CLEAR_CLEARED: return Language.SCHEDULE_CLEAR_CLEARED;
            case CREATE_USAGE: return Language.SCHEDULE_CREATE_USAGE;
            case CREATE_CREATED: return Language.SCHEDULE_CREATE_CREATED;
            case CREATE_EVENT_DOESNT_EXIST: return Language.SCHEDULE_CREATE_EVENT_DOESNT_EXIST;
            case CREATE_INCORRECT_DAY_FORMAT: return Language.SCHEDULE_CREATE_INCORRECT_DAY_FORMAT;
            case CREATE_INCORRECT_TIME_FORMAT: return Language.SCHEDULE_CREATE_INCORRECT_TIME_FORMAT;
            case DELETE_USAGE: return Language.SCHEDULE_DELETE_USAGE;
            case DELETE_DOESNT_EXIST: return Language.SCHEDULE_DELETE_DOESNT_EXIST;
            case DELETE_DELETED: return Language.SCHEDULE_DELETE_DELETED;
            case LIST_NO_SCHEDULES: return Language.SCHEDULE_LIST_NO_SCHEDULES;
            case LIST_CURRENT_TIME: return Language.SCHEDULE_LIST_CURRENT_TIME;
            case LIST_DAY_FORMAT: return Language.SCHEDULE_LIST_DAY_FORMAT;
            case LIST_TITLE: return Language.SCHEDULE_LIST_TITLE;
            case LIST_PLAYER_FORMAT: return Language.SCHEDULE_LIST_PLAYER_FORMAT;
            case LIST_ADMIN_FORMAT: return Language.SCHEDULE_LIST_ADMIN_FORMAT;
            case COMMANDS_COMMAND_NOT_FOUND: return Language.COMMANDS_COMMAND_NOT_FOUND;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            default: throw new IllegalArgumentException("Unknown schedule message: " + message);
        }
    }

    @Override
    public void broadcast(String message, String permission) {
        Messages.sendMessage(message, permission);
    }
}
