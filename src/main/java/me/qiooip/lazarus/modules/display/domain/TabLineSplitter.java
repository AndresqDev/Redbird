package me.qiooip.lazarus.modules.display.domain;

public final class TabLineSplitter {

    private static final char COLOR_CHAR = '\u00a7';

    private TabLineSplitter() {
    }

    public static Split split(String line, ColorTail colorTail) {
        String prefix;
        String suffix;

        if(line.length() > 16) {
            int split = line.charAt(15) == COLOR_CHAR ? 15 : 16;

            prefix = line.substring(0, split);
            suffix = colorTail.lastColors(prefix) + line.substring(split);
        } else {
            prefix = line;
            suffix = "";
        }

        return new Split(prefix, suffix.length() > 16 ? suffix.substring(0, 16) : suffix);
    }

    public interface ColorTail {

        String lastColors(String prefix);
    }

    public static final class Split {

        private final String prefix;
        private final String suffix;

        public Split(String prefix, String suffix) {
            this.prefix = prefix;
            this.suffix = suffix;
        }

        public String getPrefix() {
            return this.prefix;
        }

        public String getSuffix() {
            return this.suffix;
        }
    }
}
