package me.qiooip.lazarus.modules.leaderboard.api;

public enum PlayerBoardType {

    KILLS("kills"),
    DEATHS("deaths"),
    BALANCE("balance"),
    KILLSTREAK("killstreak");

    private final String paramName;

    PlayerBoardType(String paramName) {
        this.paramName = paramName;
    }

    public String getParamName() {
        return this.paramName;
    }

    public static PlayerBoardType getByName(String name) {
        for(PlayerBoardType type : values()) {
            if(type.paramName.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}
