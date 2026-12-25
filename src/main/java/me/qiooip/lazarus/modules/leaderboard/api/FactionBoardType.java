package me.qiooip.lazarus.modules.leaderboard.api;

public enum FactionBoardType {

    KILLS("kills"),
    POINTS("points"),
    BALANCE("balance"),
    KOTHS_CAPPED("koths");

    private final String paramName;

    FactionBoardType(String paramName) {
        this.paramName = paramName;
    }

    public String getParamName() {
        return this.paramName;
    }

    public static FactionBoardType getByName(String name) {
        for(FactionBoardType type : values()) {
            if(type.paramName.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}
