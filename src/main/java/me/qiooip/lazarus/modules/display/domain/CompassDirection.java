package me.qiooip.lazarus.modules.display.domain;

public final class CompassDirection {

    private CompassDirection() {
    }

    public static String fromYaw(float yaw) {
        switch(Math.round(yaw / 45f) & 0x7) {
            case 0:
                return "S";
            case 1:
                return "SW";
            case 2:
                return "W";
            case 3:
                return "NW";
            case 4:
                return "N";
            case 5:
                return "NE";
            case 6:
                return "E";
            default:
                return "SE";
        }
    }
}
