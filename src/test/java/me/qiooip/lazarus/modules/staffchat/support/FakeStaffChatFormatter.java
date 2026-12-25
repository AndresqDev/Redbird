package me.qiooip.lazarus.modules.staffchat.support;

import me.qiooip.lazarus.modules.staffchat.api.StaffChatFormatter;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffChatFormatter implements StaffChatFormatter {

    public final List<Call> calls = new ArrayList<>();

    @Override
    public String joinArguments(String[] args, String delimiter, int start) {
        this.calls.add(new Call(args, delimiter, start));
        StringBuilder builder = new StringBuilder();
        for(int index = start - 1; index < args.length; index++) {
            if(builder.length() > 0) {
                builder.append(delimiter);
            }
            builder.append(args[index]);
        }
        return builder.toString();
    }

    public static final class Call {

        public final String[] args;
        public final String delimiter;
        public final int start;

        private Call(String[] args, String delimiter, int start) {
            this.args = args;
            this.delimiter = delimiter;
            this.start = start;
        }
    }
}
