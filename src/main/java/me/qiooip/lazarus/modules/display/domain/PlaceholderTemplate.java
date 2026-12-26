package me.qiooip.lazarus.modules.display.domain;

import java.util.function.Function;

public final class PlaceholderTemplate {

    private PlaceholderTemplate() {
    }

    public static Function<String, String> parse(String value, String placeholder) {
        if(value.isEmpty()) {
            return null;
        }

        int indexOf = value.indexOf(placeholder);

        if(indexOf == 0) {
            String finalPlaceholder = value.replace(placeholder, "");
            return result -> result + finalPlaceholder;
        }

        String[] placeholderParts = value.split(placeholder);

        if(placeholderParts.length == 1) {
            return result -> placeholderParts[0] + result;
        }

        return result -> placeholderParts[0] + result + placeholderParts[1];
    }
}
